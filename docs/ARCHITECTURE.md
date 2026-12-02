# Architecture

The repository is a Gradle multi-project build. `core` owns immutable snapshots, API-key lifecycle, bounded HTTP serving and JSON encoding. `paper-1_21` and `paper-26` are separate Paper adapters. `velocity` independently discovers registered backends and reads proxy-connected players. Platform APIs are not referenced by core.

Platform collectors publish `ServerSnapshot` values through an `AtomicReference`; request workers only read the last immutable snapshot. Paper collection is scheduled synchronously using Bukkit's scheduler. Velocity uses a single scheduled collector and asynchronous server-list ping futures, with no more than eight ping requests in flight. No API request triggers a backend ping.

The HTTP implementation uses the JDK `jdk.httpserver` module with four to eight worker threads and a 128-task bounded queue. API calls are GET-only. A global constant-memory token bucket limits to 30 requests/second with burst 60. Listener defaults are loopback (`127.0.0.1`). Authentication is an opaque random 256-bit token loaded from `api-key.txt`; no secrets are logged.

Shutdown stops the listener and worker executor. Paper task cancellation is performed on disable; Velocity stops its scheduler. The v1 response envelope carries snapshot `observedAt`, response `generatedAt`, age and freshness. Remote TLS remains the operator's responsibility through a trusted reverse proxy/private network.
