#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
SERVER_DIR="$(realpath -e "${1:?usage: smoke-paper.sh <test-server-dir> <java-bin> <plugin-jar> <http-port> <label> <version-substring> <java-major>}")"
JAVA_BIN="$(realpath -e "${2:?missing java binary}")"
PLUGIN_JAR="$(realpath -e "${3:?missing plugin JAR}")"
HTTP_PORT="${4:?missing API port}"
LABEL="${5:?missing label}"
EXPECTED_VERSION="${6:?missing expected Paper version substring}"
EXPECTED_JAVA="${7:?missing expected Java major version}"
SERVER_JAR="$SERVER_DIR/server.jar"
LOG="$SERVER_DIR/netra-server.log"

[[ -f "$SERVER_JAR" && -f "$PLUGIN_JAR" ]] || { echo "Missing server or plugin JAR" >&2; exit 2; }
mkdir -p "$SERVER_DIR/plugins/Netra"
install -m 0644 "$PLUGIN_JAR" "$SERVER_DIR/plugins/Netra.jar"
cat > "$SERVER_DIR/plugins/Netra/config.yml" <<EOF
http:
  bind-address: "127.0.0.1"
  port: $HTTP_PORT
  snapshot-interval-seconds: 2
EOF
cat > "$SERVER_DIR/eula.txt" <<'EOF'
# Minecraft EULA accepted by the repository owner for isolated local testing only.
eula=true
EOF
cat > "$SERVER_DIR/server.properties" <<EOF
server-ip=127.0.0.1
server-port=25565
online-mode=false
enforce-secure-profile=false
max-players=8
view-distance=2
simulation-distance=2
motd=Netra isolated test
EOF

PID=''
stop_server() {
  if [[ -n "$PID" ]] && kill -0 "$PID" 2>/dev/null; then
    kill -TERM "$PID" 2>/dev/null || true
    for _ in $(seq 1 20); do
      kill -0 "$PID" 2>/dev/null || break
      sleep 1
    done
    kill -KILL "$PID" 2>/dev/null || true
    wait "$PID" 2>/dev/null || true
  fi
}
trap stop_server EXIT

start_server() {
  (cd "$SERVER_DIR" && exec "$JAVA_BIN" -Xms512M -Xmx1536M -XX:ActiveProcessorCount=4 -jar "$SERVER_JAR" --nogui) >"$LOG" 2>&1 &
  PID=$!
  python3 - "$HTTP_PORT" "$PID" <<'PY'
import sys,time,urllib.request,urllib.error
port,pid=sys.argv[1],int(sys.argv[2])
base=f'http://127.0.0.1:{port}'
for _ in range(180):
    try:
        with urllib.request.urlopen(base+'/health/ready',timeout=1) as r:
            if r.status==200: break
    except Exception:
        pass
    try:
        import os
        os.kill(pid,0)
    except OSError:
        raise SystemExit('Paper process exited before API became ready')
    time.sleep(1)
else:
    raise SystemExit('Timed out waiting for API readiness')
with urllib.request.urlopen(base+'/health/live',timeout=2) as r:
    assert r.status==200 and r.read()==b'{"status":"ok"}'
PY
}

verify_api() {
  python3 - "$HTTP_PORT" "$SERVER_DIR/plugins/Netra/api-key.txt" "$LABEL" "$EXPECTED_VERSION" "$EXPECTED_JAVA" <<'PY'
import json,sys,urllib.request,urllib.error
port,keyfile,label,expected_version,expected_java=sys.argv[1:]
base=f'http://127.0.0.1:{port}'
with open(keyfile,encoding='ascii') as f: key=f.read().strip()
def request(path,token=None,method='GET'):
    headers={}
    if token is not None: headers['Authorization']='Bearer '+token
    req=urllib.request.Request(base+path,headers=headers,method=method)
    try:
        with urllib.request.urlopen(req,timeout=4) as r: return r.status,r.headers,r.read()
    except urllib.error.HTTPError as e: return e.code,e.headers,e.read()
status,headers,body=request('/api/v1/status')
assert status==401, (label,status)
assert key not in body.decode('utf-8','replace')
status,headers,body=request('/api/v1/status?token='+key)
assert status==401, (label,status)
status,headers,body=request('/api/v1/status',key)
assert status==200, (label,status)
data=json.loads(body)
assert data['data']['edition']=='PAPER' and data['meta']['apiVersion']=='v1'
assert headers.get('Cache-Control')=='no-store'
status,_,body=request('/api/v1/server',key)
assert status==200, (label,status)
server=json.loads(body)['data']
assert expected_version in server['version'], (label,server.get('version'))
assert server['javaVersion'].split('.')[0]==expected_java, (label,server.get('javaVersion'))
status,headers,_=request('/api/v1/status',key,'POST')
assert status==405 and headers.get('Allow')=='GET', (label,status)
print(f'{label}: health/auth/status/method smoke checks passed; key not emitted')
PY
}

start_server
verify_api
if [[ "${BENCHMARK_HTTP:-0}" == "1" ]]; then
  python3 "$ROOT/dev-environment/scripts/benchmark-paper-http.py" \
    --port "$HTTP_PORT" --key-file "$SERVER_DIR/plugins/Netra/api-key.txt" \
    --seconds "${BENCHMARK_SECONDS:-8}" --concurrency "${BENCHMARK_CONCURRENCY:-4}"
fi
stop_server
PID=''
