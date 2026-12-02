#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
SERVER_DIR="$(realpath -e "${1:?usage: smoke-velocity.sh <server-dir> <java-bin> <plugin-jar> <api-port> <proxy-port>}")"
JAVA_BIN="$(realpath -e "${2:?missing java binary}")"
PLUGIN_JAR="$(realpath -e "${3:?missing Velocity plugin JAR}")"
API_PORT="${4:?missing API port}"
PROXY_PORT="${5:?missing proxy port}"
SERVER_JAR="$SERVER_DIR/server.jar"
LOG="$SERVER_DIR/netra-velocity.log"
TEMPLATE_URL="https://raw.githubusercontent.com/PaperMC/Velocity/300f5d0/proxy/src/main/resources/default-velocity.toml"
[[ -f "$SERVER_JAR" && -f "$PLUGIN_JAR" ]] || { echo 'Missing local Velocity server or plugin JAR' >&2; exit 2; }
mkdir -p "$SERVER_DIR/plugins"
install -m 0644 "$PLUGIN_JAR" "$SERVER_DIR/plugins/Netra-Velocity.jar"
# Use the official release-line template, then restrict every listener used here to loopback.
mkdir -p "$SERVER_DIR/plugins/netra"
cat > "$SERVER_DIR/plugins/netra/config.yml" <<EOF
http:
  bind-address: "127.0.0.1"
  port: $API_PORT
  snapshot-interval-seconds: 2
  backend-ping-interval-seconds: 10
EOF
curl -fsSL "$TEMPLATE_URL" -o "$SERVER_DIR/velocity.toml"
python3 - "$SERVER_DIR/velocity.toml" "$API_PORT" "$PROXY_PORT" <<'PY'
import pathlib,sys
p=pathlib.Path(sys.argv[1]); api_port,proxy_port=sys.argv[2:]
s=p.read_text()
s=s.replace('bind = "0.0.0.0:25565"', f'bind = "127.0.0.1:{proxy_port}"')
s=s.replace('online-mode = true', 'online-mode = false')
s=s.replace('force-key-authentication = true', 'force-key-authentication = false')
s=s.replace('player-info-forwarding-mode = "NONE"', 'player-info-forwarding-mode = "modern"')
s=s.replace('lobby = "127.0.0.1:30066"', 'lobby = "127.0.0.1:25565"')
s=s.replace('factions = "127.0.0.1:30067"', 'factions = "127.0.0.1:25566"')
s=s.replace('minigames = "127.0.0.1:30068"', 'minigames = "127.0.0.1:25567"')
p.write_text(s)
if f'127.0.0.1:{proxy_port}' not in s or 'player-info-forwarding-mode = "modern"' not in s:
    raise SystemExit('failed to restrict Velocity configuration')
PY
python3 - "$SERVER_DIR/forwarding.secret" <<'PY'
import os,secrets,sys
fd=os.open(sys.argv[1], os.O_WRONLY|os.O_CREAT|os.O_TRUNC, 0o600)
with os.fdopen(fd,'w',encoding='ascii') as f: f.write(secrets.token_urlsafe(48)+'\n')
PY
PID=''
stop_server() {
  if [[ -n "$PID" ]] && kill -0 "$PID" 2>/dev/null; then
    kill -TERM "$PID" 2>/dev/null || true
    for _ in $(seq 1 20); do kill -0 "$PID" 2>/dev/null || break; sleep 1; done
    kill -KILL "$PID" 2>/dev/null || true
    wait "$PID" 2>/dev/null || true
  fi
}
trap stop_server EXIT
(cd "$SERVER_DIR" && exec "$JAVA_BIN" -Xms256M -Xmx768M -XX:ActiveProcessorCount=4 -jar "$SERVER_JAR") >"$LOG" 2>&1 &
PID=$!
python3 - "$API_PORT" "$PID" <<'PY'
import os,sys,time,urllib.request
port,pid=sys.argv[1],int(sys.argv[2]); url=f'http://127.0.0.1:{port}/health/ready'
for _ in range(90):
    try:
        with urllib.request.urlopen(url,timeout=1) as r:
            if r.status==200: break
    except Exception: pass
    try: os.kill(pid,0)
    except OSError: raise SystemExit('Velocity exited before plugin API became ready')
    time.sleep(1)
else: raise SystemExit('timed out waiting for Velocity API readiness')
PY
python3 - "$API_PORT" "$SERVER_DIR/plugins/netra/api-key.txt" "$SERVER_DIR/netra-velocity.log" <<'PY'
import json,pathlib,sys,time,urllib.error,urllib.request
port,keyfile,log=sys.argv[1:]; base=f'http://127.0.0.1:{port}'; key=pathlib.Path(keyfile).read_text(encoding='ascii').strip()
def call(path,token=None,method='GET'):
    h={}
    if token is not None: h['Authorization']='Bearer '+token
    req=urllib.request.Request(base+path,headers=h,method=method)
    try:
        with urllib.request.urlopen(req,timeout=4) as r:return r.status,r.headers,json.loads(r.read())
    except urllib.error.HTTPError as e:return e.code,e.headers,json.loads(e.read())
assert call('/api/v1/status')[0]==401
status,headers,body=call('/api/v1/status',key)
assert status==200 and body['data']['edition']=='VELOCITY', (status,body)
status,_,servers=call('/api/v1/servers',key)
assert status==200 and any(s['name']=='lobby' for s in servers['data']['items']), (status,servers)
status,_,players=call('/api/v1/servers/lobby/players',key)
assert status==200 and players['data']['pagination']['total']==0, (status,players)
health=None
for _ in range(12):
    status,_,health=call('/api/v1/servers/lobby/health',key)
    if status==200 and health['data']['health']=='OFFLINE': break
    time.sleep(1)
assert status==200 and health['data']['health']=='OFFLINE', (status,health)
status,headers,_=call('/api/v1/status',key,'POST')
assert status==405 and headers.get('Allow')=='GET'
# The configured backend is intentionally unavailable; this validates registry discovery and cached-offline semantics only.
print('Velocity 4.3.1: loopback API readiness, bearer auth, registered backend, empty backend-player route, cached health, and GET-only checks passed; no real client/backend login was attempted; secrets not printed.')
PY
