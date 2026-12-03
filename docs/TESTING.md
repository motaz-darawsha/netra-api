# Testing and runtime evidence

## Build and API contract

On 2026-12-02, after the Netra package, class names, descriptors, plugin ID, and artifact names were changed, this command completed from the repository root without using a build cache:

```sh
JAVA_HOME_21_X64=/path/to/jdk-21 JAVA_HOME_25_X64=/path/to/jdk-25 \
  ./gradlew --no-daemon --no-build-cache clean build --write-locks --write-verification-metadata sha256
```

The build succeeded with JDK 21.0.13.1 and Temurin JDK 25.0.5.1+2, using Gradle 9.9.3. The core JUnit suite reported 14 tests, 0 failures, 0 errors, and 0 skipped tests; the `integration-tests` module currently contains no tests. All three built JAR descriptors were inspected and identify Netra. Artifact SHA-256 values are recorded in `docs/reviews/plugin-artifact-checksums.sha256`. Redocly CLI 2.86.0 lint also passed for `docs/openapi.yaml` on 2026-12-02.

## Paper runtime smoke

The Netra artifacts passed isolated loopback smoke tests on 2026-12-02:

- Paper 1.21.11 build 132 on Java 21, using `Netra-Paper-1.21.11.jar`.
- Paper 26.1.2 build 74 and Paper 26.3 build 272 on Java 25, using `Netra-Paper-26.x.jar`.

The harness checked `/health/ready`, `/health/live`, an unauthenticated protected route, rejection of a query-string token, authenticated `/api/v1/status` and `/api/v1/server`, metadata matching the runtime, and rejection of POST with `Allow: GET`. The API key was not printed. The configured Paper listeners were loopback-only and used test ports 18765–18767. No Minecraft player joined with the actual protocol, so real player data and player-list population remain NOT RUN.

To repeat a Paper smoke test, use the corresponding isolated local test-server directory and Java executable:

```sh
bash dev-environment/scripts/smoke-paper.sh <test-server-dir> <java-bin> <plugin-jar> <http-port> <label> <version-substring> <java-major>
```

The script writes `eula=true` only for isolated local testing under the project owner's consent. Do not publish the test servers, `eula.txt`, or their worlds.

## Velocity runtime smoke

`Netra-Velocity.jar` passed a loopback smoke test on Velocity 4.3.1 build 45 / Java 25 on 2026-12-02. It checked plugin loading and readiness, HTTP 401 without a key, authenticated status, registered-backend discovery, the empty backend-player route, cached `OFFLINE` health, and rejection of POST. The test used API port 18768 and proxy port 25577, both on loopback. Velocity was configured for modern forwarding with a generated local secret separate from the API key. No player or backend login was attempted, and no forwarding handshake was tested.

The script is `dev-environment/scripts/smoke-velocity.sh`; it configures only isolated local test files and must not be pointed at a production or public proxy.

## Limited HTTP measurement

One eight-second run was performed after the Netra rename against `GET /api/v1/status` on Paper 26.3 build 272 / Java 25, over loopback, with four workers. It recorded 23,977 total requests: 297 HTTP 200, 23,680 HTTP 429, and no other status or transport errors. The observed successful-response rate was 37.12 per second. For HTTP 200 responses, latency was p50 1.394 ms, p95 4.338 ms, and p99 92.208 ms; for HTTP 429 responses it was p50 1.225 ms, p95 1.848 ms, and p99 3.164 ms. The measurement is described in `docs/reviews/performance-report.md`.

This is one brief rate-limit-dominated observation, not a capacity, saturation, soak, or production benchmark. Heap/thread use, dedicated CPU impact, and Paper tick/MSPT impact were not measured.

## Not performed or not established

There is no evidence of a real player join, a modern forwarding handshake, a Paper backend login, or complete OFFLINE/ONLINE/STALE backend-health transitions. DAST, fuzzing, slow-client and queue-saturation tests, long-duration load/soak tests, and tick/MSPT impact measurement were not performed. No comprehensive dependency vulnerability/license audit has been performed. Hosted GitHub CI passed for source commit `9e94f63ba469ac8ed8490e26cb1cead87775784b` in [run 47047036527](https://github.com/motaz-darawsha/netra-api/actions/runs/47047036527); the run validates the build, unit tests and OpenAPI lint, not the outstanding live-server scenarios. There is no exhaustive contract test for every OpenAPI route on every platform version.

JDK `HttpServer` settings such as parser/request limits are JVM-wide and may not apply if another component initializes `ServerConfig` first. Do not treat them as guaranteed per-plugin limits. The overall release gate remains **NOT READY**.

Raw terminal/server logs, API keys, Velocity forwarding secrets, local JDK distributions, test-server JARs, EULA files, and worlds are intentionally excluded from the public source tree. The committed Markdown reports summarize results without exposing local terminal paths or generated credentials.
