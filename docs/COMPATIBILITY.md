# Compatibility matrix

**Evidence refreshed:** 2026-12-02. The artifacts below were built after the Netra package, class, and plugin identity changes. Compilation targets and exact runtime observations are shown separately.

| Artifact | API dependency | Compile toolchain | Exact local runtime | Result |
|---|---|---:|---|---|
| `Netra-Paper-1.21.11.jar` | `paper-api:1.21.11-R0.1-20260511.115010-91` | Java 21 | Paper 1.21.11 build 132 / Java 21 | PASS: health readiness/liveness, authentication, status/server metadata, and GET-only smoke. |
| `Netra-Paper-26.x.jar` | `paper-api:26.1.2.build.74-stable` | Java 25 | Paper 26.1.2 build 74 / Java 25 | PASS: health readiness/liveness, authentication, status/server metadata, and GET-only smoke. |
| `Netra-Paper-26.x.jar` (forward-compatibility lane) | Same compile target | Java 25 | Paper 26.3 build 272 / Java 25 | PASS: same limited smoke assertions. This does not establish support for every Paper 26.x release. |
| `Netra-Velocity.jar` | `velocity-api:4.3.1` | Java 25 | Velocity 4.3.1 build 45 / Java 25 | PASS: plugin load, loopback API, Bearer auth, registered backend discovery, empty backend-player route, cached OFFLINE health, and GET-only method. |

Paper smoke evidence uses the Netra JARs produced by the clean build on 2026-12-02. Velocity smoke evidence was rerun with the Netra plugin ID and package. The proxy test configured modern forwarding and a distinct local forwarding secret, but did not connect a player or a Paper backend. No real-player list data was tested. Current local artifact hashes are recorded in `docs/reviews/plugin-artifact-checksums.sha256` and can be compared with freshly built outputs; no binary artifacts are committed.

Paper server metadata came from the official Fill API. Observed server-JAR SHA-256 values were: Paper 1.21.11 build 132 `5ffef465eeeb5f2a3c23a24419d97c51afd7dbb4923ff42df9a3f58bba1ccfba`; Paper 26.1.2 build 74 `1d70b1dab9cf4a6de615209a536f3a45a2186240253c428213ce2188ab95e5f7`; Paper 26.3 build 272 `39b0e9c5ff7aaf095ae2e55f514036fb3e9ecacc9b980f6aff0fe858702d2d04`. The local download script verifies SHA-256 against official metadata before use.

Toolchains observed locally: OpenJDK `javac 21.0.13.1`, Temurin `25.0.5.1+2` on Linux/aarch64, and Gradle 9.9.3. The separate Paper artifacts must remain separate; no single-JAR cross-version claim is made.

Folia and Purpur compatibility are not claimed. Velocity cached ping confirms only that a server-list ping succeeded recently. Full player/network behavior requires an actual client joining through a proxy and is not established by these HTTP smoke checks.
