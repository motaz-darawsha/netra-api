# Final handoff — Netra API

**Status date:** 2026-12-03. **Project:** read-only REST API plugins for Paper and Velocity.

## Verdict

**NOT READY for a binary release or production deployment.** Netra builds successfully and the hosted CI workflow passed after the dependency-verification and Paper lock fixes. These results do not establish player connectivity, forwarding-handshake behavior, comprehensive security, or production readiness. See `docs/reviews/RELEASE-GATE.md`.

## Source and artifacts

The public source repository is `https://github.com/motaz-darawsha/netra-api`; its slug, description, and topics have been set. The CI-fix commit is `b15e05f141048750e06ffc3f66a5e94af951af06`; [hosted CI run 47030499268](https://github.com/motaz-darawsha/netra-api/actions/runs/47030499268) passed on that commit. No tag or binary release is part of this handoff. GitHub Pages is not applicable to this server-plugin project and will not be enabled.

The clean build produced three local artifacts:

- `paper-1_21/build/libs/Netra-Paper-1.21.11.jar` — 29,139 bytes.
- `paper-26/build/libs/Netra-Paper-26.x.jar` — 29,136 bytes.
- `velocity/build/libs/Netra-Velocity.jar` — 33,078 bytes.

Their SHA-256 values are recorded in `docs/reviews/plugin-artifact-checksums.sha256`. The binaries themselves are not committed; each is reproducible from its module using the Gradle wrapper.

## Build and test evidence

After the CI fix, the local `./gradlew --no-daemon --no-build-cache clean build` succeeded on Java 21.0.13.1 and Temurin Java 25.0.5.1+2 with Gradle 9.9.3. The core JUnit suite reported 14 tests, no failures, errors, or skips. Redocly CLI 2.86.0 lint passed for `docs/openapi.yaml`, and all three plugin artifact checksums passed verification.

The initial hosted CI run, [46807043581](https://github.com/motaz-darawsha/netra-api/actions/runs/46807043581), failed because Maven dependency metadata lacked 19 required checksums and the Paper API snapshot alias conflicted with Gradle's dependency lock. The follow-up added hashes verified against Maven Central metadata/artifacts and retained the timestamped Paper API coordinate while excluding that changing snapshot component from the lock state. Hosted CI run 47030499268 then passed its Build and test and OpenAPI validation steps on commit `b15e05f`.

The Netra Paper JARs passed loopback smoke checks on Paper 1.21.11 build 132/Java 21, Paper 26.1.2 build 74/Java 25, and Paper 26.3 build 272/Java 25. The Netra Velocity JAR passed the listed API and backend-registry smoke checks on Velocity 4.3.1 build 45/Java 25. Exact assertions and limits are in `docs/TESTING.md` and `docs/COMPATIBILITY.md`.

One eight-second loopback measurement was performed on Paper 26.3 / Java 25 after the rename. It recorded 23,977 requests, of which 297 returned HTTP 200 and 23,680 returned HTTP 429. The successful-response rate was 37.12 per second. This rate-limit-dominated sample is not a capacity or soak test; details are in `docs/reviews/performance-report.md`.

## Security and release limits

No Minecraft client joined. A modern forwarding handshake, live backend login, and full OFFLINE/ONLINE/STALE health transitions were not tested. DAST, fuzzing, slow-client/queue-saturation tests, a long-duration soak, Paper tick/MSPT impact, comprehensive dependency vulnerability/license review, and maintainer release approval remain outstanding. Passing hosted CI is limited to the workflow's build, test, and OpenAPI lint checks. JDK `HttpServer` controls are JVM-wide and may be initialized by another component before Netra starts.

Local test servers, downloaded server JARs, JDK distributions, EULA files, worlds, API keys, Velocity forwarding secrets, and raw terminal logs are excluded from the source commit. No production server or public endpoint was touched.
