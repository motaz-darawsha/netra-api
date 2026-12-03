# Release gate

**VERDICT: NOT READY**

| Gate | Current evidence | Status |
|---|---|---|
| Clean Gradle build on JDK 21/25 | `docs/TESTING.md`: 14 JUnit tests, 0 failures/errors/skips; Netra JAR descriptors inspected | PASS locally and in hosted CI for commit `9e94f63` [run 47047036527](https://github.com/motaz-darawsha/netra-api/actions/runs/47047036527) |
| OpenAPI 3.1 lint | Redocly CLI 2.86.0 lint on 2026-12-03; hosted CI run [47030499268](https://github.com/motaz-darawsha/netra-api/actions/runs/47030499268) succeeded | PASS |
| Paper runtime | `docs/TESTING.md`: Paper 1.21.11/Java 21; 26.1.2 and 26.3/Java 25 | PASS for listed loopback smoke assertions only |
| Velocity runtime | `docs/TESTING.md`: Velocity 4.3.1 build 45 / Java 25, API and backend-registry routes | PASS for listed assertions; no player/backend login |
| Limited HTTP performance | `docs/reviews/performance-report.md` | PASS as one bounded loopback measurement only; not saturation/soak/tick impact |
| Security testing | JUnit/API negatives, smoke auth, key file/rotation tests, static review reports | PARTIAL; no DAST, fuzzing, slow-client or queue-saturation testing |
| Paper player/network behavior | No protocol player joined; no modern-forwarding handshake | NOT RUN |
| Full Velocity backend-health transitions | Registered backend and cached OFFLINE ping only; live backend not connected | PARTIAL |
| JDK parser/connection controls | JDK `HttpServer` uses JVM-wide properties that may be initialized earlier by another component | RESIDUAL RISK / NOT VERIFIED per plugin |
| Dependency vulnerability and license audit | Gradle lock and SHA-256 verification present; Apache-2.0 selected | PARTIAL; no comprehensive vulnerability/license scan recorded |
| Independent code/red-team review | Reports in `docs/reviews/`; behavior build/smokes rerun after rename | Follow-up recorded; maintainer sign-off still required |
| Hosted CI / repository metadata | Public repository is `motaz-darawsha/netra-api` with description and topics set; CI run [47030499268](https://github.com/motaz-darawsha/netra-api/actions/runs/47030499268) passed on `b15e05f` | PASS for hosted build, tests, and OpenAPI validation |
| Tag and binary release | Tag [`1.0.0`](https://github.com/motaz-darawsha/netra-api/releases/tag/1.0.0) and three platform JARs plus `SHA256SUMS` were published as a GitHub prerelease. | Published as limited preview; NOT PRODUCTION READY |

Keep this verdict until the remaining integration, security, dependency-audit, and maintainer-approval gates are completed with evidence. Require hosted CI to remain green for any release commit. Local test servers, EULA files, worlds, API keys, forwarding secrets, JDKs, and downloaded server JARs must remain excluded from any source commit. No production or public server was targeted.
