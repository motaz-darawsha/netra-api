# Netra API v1

Netra is read-only and serves JSON under `/api/v1`. All `/api/v1/**` requests require `Authorization: Bearer <API_KEY>`. The key is generated on first successful startup and stored in the plugin data directory: `plugins/Netra/api-key.txt` for Paper, or `plugins/netra/api-key.txt` for Velocity. The key is never accepted in URLs. Replacing the file and restarting rotates the key. Keep the listener on loopback unless a trusted TLS reverse proxy/private network and firewall are configured.

Unauthenticated probes are `GET /health/live` and `GET /health/ready`; they reveal only `ok`, `ready`, or an unavailable status. Paper exposes `/status`, `/server`, `/players`, and `/players/{uuid}`. Velocity exposes `/status`, `/players`, `/players/{uuid}`, `/servers`, `/servers/{serverName}`, `/servers/{serverName}/players`, and `/servers/{serverName}/health`.

Player data is limited to UUID, username and (Velocity only) a known current backend name. Backend addresses and IP addresses are not returned. The server list is obtained from Velocity's registered-server collection. Ping health is cached; `ONLINE` only means the most recent scheduled server-list ping succeeded, not that the backend application is healthy.

`limit` defaults to 50 and accepts 1–100. `offset` defaults to 0 and accepts 0–100000. Invalid and repeated query parameters return 400. Responses include `meta.observedAt`, `meta.generatedAt`, `meta.dataAgeMs`, and `meta.freshness`. UTC ISO-8601 timestamps are used. Error responses carry a generic code/message and opaque request ID. Unsupported methods return 405 with `Allow: GET`; unknown resources return 404; missing/invalid credentials return 401; excessive rate returns 429.

The routes and response contract are unchanged by the Netra rename. See [`openapi.yaml`](openapi.yaml) for the machine-readable v1 contract. Examples and the contract remain subject to runtime-parity checks.
