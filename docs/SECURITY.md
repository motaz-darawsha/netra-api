# Security guide

Default listener address is `127.0.0.1`; default ports are 8765 (Paper) and 8766 (Velocity). Do not expose these ports directly to the public internet. For remote access, terminate HTTPS in an operator-managed reverse proxy and firewall the plugin port to trusted local/proxy interfaces. A bearer token authenticates but does not encrypt network traffic. CORS is disabled.

The plugin generates an opaque 256-bit random bearer token and persists it under the plugin data folder as `api-key.txt`. On POSIX filesystems the file is restricted to owner read/write where supported. Operators should read the file locally and provide it only to trusted clients via a secret manager. Never paste it into issue reports or query strings. To rotate the key: stop the server/proxy, replace or remove `api-key.txt`, restart the plugin, and read the newly generated key; the prior key is rejected.

Only online identity fields are exposed. No IP, address, world, permission, inventory, chat, command, remote admin, or write route exists in v1. Velocity ping is cached server-list health only. Keep backend addresses private and use separate forwarding secrets for Minecraft forwarding.

Report vulnerabilities through GitHub Security Advisories for the repository. No security contact email has been supplied. Do not run tests against third-party/public servers.

Security verification remains incomplete until the negative API suite, real-server bind/listener checks, key rotation test, fuzz/load tests and independent review pass. See [`reviews/threat-model.md`](reviews/threat-model.md).

## JDK HttpServer process-wide limits

The implementation sets default values (without overriding operator-supplied system properties) for JDK `HttpServer` parser/connection controls such as `jdk.httpserver.maxConnections` and `sun.net.httpserver.*`. These are JVM-wide JDK properties, not per-plugin settings. If another component initializes the JDK `HttpServer` configuration before Netra loads, the defaults may no longer take effect; pre-existing system properties also take precedence. Therefore these values are defense-in-depth, not a verified per-instance guarantee. The server still enforces its own path/query checks and bounded worker/queue configuration. Runtime validation of parser limits, slow-client behavior, and queue saturation remains a release-gate item.
