# ADR 0001: HTTP and JSON implementation
Status: Accepted for initial implementation; unit and limited runtime verification passed; comprehensive runtime/security verification remains pending.

## Context
The plugin must serve authenticated read-only JSON on Java 21 and 25. It must use a bounded executor, shut down cleanly, and minimize shaded dependencies/classloader collisions.

## Decision
Use the JDK `com.sun.net.httpserver.HttpServer` API and a small internal JSON encoder for API-owned scalar/map/list values. Use an explicitly bounded `ThreadPoolExecutor` (4–8 workers, queue 128), loopback bind defaults, and no request bodies. The encoder rejects unsupported types and escapes JSON control characters.

## Rationale
Oracle documents `HttpServer` in `jdk.httpserver` for Java 21 and Java 25 and states that requests are submitted to the configured `Executor`. No JSON runtime library is bundled, avoiding shading and dependency-license concerns. The trade-off is maintaining a narrow serializer and validating its output against OpenAPI.

## Consequences
Unit and loopback smoke tests cover the initial implementation, but exhaustive OpenAPI parity and integration tests remain required for escaping, types, errors and Unicode. JDK parser-level request limits and executor-rejection behavior need additional real-server testing. The selected server does not provide operator-facing TLS configuration; remote use must terminate TLS in an operator-managed proxy.
