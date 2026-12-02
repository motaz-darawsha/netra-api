#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
SERVERS="$ROOT/dev-environment/servers"
REPORTS="$ROOT/dev-environment/reports"
mkdir -p "$SERVERS" "$REPORTS"
python3 - "$SERVERS" "$REPORTS" <<'PY'
import hashlib, json, pathlib, sys, urllib.request
servers, reports = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
ua = 'NetraAPI/0.1 (+https://github.com/motaz-darawsha/netra-api)'
def json_get(url):
    req = urllib.request.Request(url, headers={'User-Agent': ua})
    with urllib.request.urlopen(req, timeout=30) as r: return json.load(r)
def install(project, version, target):
    rows=json_get(f'https://fill.papermc.io/v3/projects/{project}/versions/{version}/builds')
    stable=[row for row in rows if row.get('channel')=='STABLE' and row.get('downloads',{}).get('server:default')]
    if not stable: raise SystemExit(f'No STABLE build returned for {project} {version}')
    build=stable[0]; asset=build['downloads']['server:default']; dest=servers/target; dest.mkdir(parents=True,exist_ok=True)
    req=urllib.request.Request(asset['url'],headers={'User-Agent':ua})
    with urllib.request.urlopen(req,timeout=180) as r, (dest/'server.jar').open('wb') as out:
        h=hashlib.sha256()
        while block:=r.read(1024*1024): out.write(block); h.update(block)
    expected=asset['checksums']['sha256']
    if h.hexdigest()!=expected: (dest/'server.jar').unlink(missing_ok=True); raise SystemExit(f'SHA-256 mismatch: {target}')
    (dest/'.download-manifest.json').write_text(json.dumps({'project':project,'version':version,'build':build.get('id'),'channel':build.get('channel'),'url':asset['url'],'sha256':expected},indent=2)+'\n')
    with (reports/'server-downloads.txt').open('a') as f: f.write(f'{target}: {project} {version} build {build.get("id")} {build.get("channel")} sha256={expected} url={asset["url"]}\n')
    print(f'Verified {target}: {project} {version} build {build.get("id")} sha256={expected}')
install('paper','1.21.11','paper-1_21_11-java21')
install('paper','26.1.2','paper-26_1-java25')
install('paper','26.3','paper-latest-stable-java25')
install('velocity','4.3.1','velocity-stable-java25')
PY
