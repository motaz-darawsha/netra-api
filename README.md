<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/netra-logo-bone.png">
    <img src=".github/assets/netra-logo-ink.png" width="320" alt="Netra — live network intelligence">
  </picture>
</p>

<h1 align="center">Netra API</h1>

<p align="center">Read-only REST API plugins for Paper and Velocity Minecraft servers.</p>

The Paper edition exposes status and currently online players from one server. The Velocity edition runs on the proxy and discovers its registered backend servers; it does not require installing the Paper edition on those backends.

Source: [GitHub repository](https://github.com/motaz-darawsha/netra-api). Documentation: [English](https://motaz-darawsha.github.io/netra-api-docs/) · [العربية](https://motaz-darawsha.github.io/netra-api-docs/ar/).

Netra 1.0.0 is a limited preview, not a production-ready release. Hosted CI passed on release source revision `9e94f63` ([run 47047036527](https://github.com/motaz-darawsha/netra-api/actions/runs/47047036527)). This checks the clean build, unit tests, and OpenAPI lint, but limited loopback smoke tests do not establish full player connectivity, modern forwarding, backend login, security-test coverage, or production readiness. The release gate remains **NOT READY**. See [`docs/IMPLEMENTATION-STATUS.md`](docs/IMPLEMENTATION-STATUS.md), [`docs/COMPATIBILITY.md`](docs/COMPATIBILITY.md), and [`docs/reviews/RELEASE-GATE.md`](docs/reviews/RELEASE-GATE.md).

## Modules and artifacts

- `paper-1_21` builds `Netra-Paper-1.21.11.jar` for Java 21 and the Paper 1.21.11 line.
- `paper-26` builds `Netra-Paper-26.x.jar` for Java 25, compiled against Paper 26.1.2; runtime evidence is limited to the versions listed in the compatibility matrix.
- `velocity` builds `Netra-Velocity.jar` for Java 25 and Velocity 4.x.
- `core` contains the shared read-only API, immutable snapshots, Bearer authentication, and HTTP limits.

Paper and Velocity are separate plugin artifacts. Install only the artifact for the target platform. Folia and Purpur compatibility are not claimed.

## Security model

The HTTP listener binds to `127.0.0.1` by default. Every `/api/v1/**` request requires `Authorization: Bearer <API_KEY>`. The API supports GET only. A 256-bit key is generated locally in the plugin data directory. Paper uses `plugins/Netra/api-key.txt`; Velocity uses its `plugins/netra/` data directory. Do not put the key in a URL, issue, commit, screenshot, or log.

A Bearer token authenticates but does not encrypt traffic. Keep the listener on loopback for local use. For remote clients, use an operator-managed TLS reverse proxy or private network with restrictive firewall rules. The API key is unrelated to Velocity's Minecraft forwarding secret. Backend health in Velocity is based on a cached server-list ping, not an application-level health check.

## Compatibility and verification

As of 2026-12-02, a clean Gradle build completed on Java 21 and 25, with 14 JUnit tests and no failures, errors, or skipped tests. Redocly lint passed for `docs/openapi.yaml`. Netra-built artifacts passed limited loopback smoke checks on Paper 1.21.11/Java 21; Paper 26.1.2 and 26.3/Java 25; and Velocity 4.3.1/Java 25.

No Minecraft player joined during these tests. A modern forwarding handshake, player-list population from a real client, live backend login and health transitions, DAST, fuzzing, slow-client/queue saturation, soak testing, tick-impact measurement, comprehensive dependency vulnerability/license review, and additional security coverage remain incomplete. The release source revision passed hosted CI ([run 47047036527](https://github.com/motaz-darawsha/netra-api/actions/runs/47047036527)); this does not close the integration and security gaps. Do not describe Netra as production-ready. Full details and the measured versions are in [`docs/TESTING.md`](docs/TESTING.md) and [`docs/reviews/RELEASE-GATE.md`](docs/reviews/RELEASE-GATE.md).

## Build

Building requires JDK 21, JDK 25, and the checked-in Gradle wrapper. Set each JDK path to a local installation:

```sh
JAVA_HOME_21_X64=/path/to/jdk-21 JAVA_HOME_25_X64=/path/to/jdk-25 \
  ./gradlew --no-daemon --no-build-cache clean build --write-locks --write-verification-metadata sha256
```

Lint the machine-readable API contract with:

```sh
npx --yes @redocly/cli@2.86.0 lint docs/openapi.yaml
```

The local Paper and Velocity smoke scripts are in `dev-environment/scripts/`. They are for isolated test servers only; do not use them on production or public servers. Test-server JARs, local JDKs, EULA files, worlds, API keys, forwarding secrets, and raw server logs are excluded from Git.

## API and license

The normative v1 contract is [`docs/openapi.yaml`](docs/openapi.yaml). Operator guidance is in [`docs/API.md`](docs/API.md), with error handling and response semantics in [`docs/TESTING.md`](docs/TESTING.md). TPS/MSPT metrics and write operations are outside the scope of v1.

The project is licensed under Apache-2.0; see [`LICENSE`](LICENSE). The Netra name and eye mark are brand assets of the project and are not granted for reuse as a separate identity.
