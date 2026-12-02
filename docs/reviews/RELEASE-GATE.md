# Release gate

**VERDICT: NOT READY**

| Gate | Current evidence | Status |
|---|---|---|
| Clean Gradle build on JDK 21/25 | `docs/TESTING.md`: 14 JUnit tests, 0 failures/errors/skips; Netra JAR descriptors inspected | PASS locally |
| OpenAPI 3.1 lint | Redocly CLI 2.86.0 lint on 2026-12-02; summary in `docs/TESTING.md` | PASS |
| Paper runtime | `docs/TESTING.md`: Paper 1.21.11/Java 21; 26.1.2 and 26.3/Java 25 | PASS for listed loopback smoke assertions only |
| Velocity runtime | `docs/TESTING.md`: Velocity 4.3.1 build 45 / Java 25, API and backend-registry routes | PASS for listed assertions; no player/backend login |
| Limited HTTP performance | `docs/reviews/performance-report.md` | PASS as one bounded loopback measurement only; not saturation/soak/tick impact |
| Security testing | JUnit/API negatives, smoke auth, key file/rotation tests, static review reports | PARTIAL; no DAST, fuzzing, slow-client or queue-saturation testing |
| Paper player/network behavior | No protocol player joined; no modern-forwarding handshake | NOT RUN |
| Full Velocity backend-health transitions | Registered backend and cached OFFLINE ping only; live backend not connected | PARTIAL |
| JDK parser/connection controls | JDK `HttpServer` uses JVM-wide properties that may be initialized earlier by another component | RESIDUAL RISK / NOT VERIFIED per plugin |
| Dependency vulnerability and license audit | Gradle lock and SHA-256 verification present; Apache-2.0 selected | PARTIAL; no comprehensive vulnerability/license scan recorded |
| Independent code/red-team review | Reports in `docs/reviews/`; behavior build/smokes rerun after rename | Follow-up recorded; maintainer sign-off still required |
| Hosted CI / repository metadata | Public repository renamed to `motaz-darawsha/netra-api` with description and topics set; workflow definitions exist, but no hosted CI run. | METADATA SET / CI NOT RUN |
| Tag and binary release | No tag or binary release created | NOT RELEASED |

Do not change this verdict until the remaining integration, security, dependency, CI, and maintainer-approval gates are completed with evidence. Local test servers, EULA files, worlds, API keys, forwarding secrets, JDKs, and downloaded server JARs must remain excluded from any source commit. No production or public server was targeted.
