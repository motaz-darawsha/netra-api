# Implementation status (2026-12-03)

| Milestone | Status | Evidence / blockers |
|---|---|---|
| M0 environment/source verification | PASS locally | Ubuntu Linux aarch64, 6 CPUs; JDK 21.0.13.1 and Temurin 25.0.5.1+2; Gradle 9.9.3. Toolchain/distribution hashes checked; official version metadata recorded. |
| M1 architecture/API/threat model | PASS with residuals | ADR-0001..0003, OpenAPI lint, architecture/security docs and STRIDE model present. Exhaustive implementation-contract testing and review sign-off remain. |
| M2 core and HTTP security | PASS for unit/negative scope | Netra clean build includes 14 JUnit tests. Auth-before-rate-limit, key rotation, weak-key diversity rejection, protected routes, GET-only behavior, and validation cases have tests. DAST/fuzz/slow-client/queue saturation are NOT RUN. |
| M3 Paper editions | PASS for tested matrix | Netra artifacts passed local smoke on Paper 1.21.11 build 132 / Java 21; Paper 26.1.2 build 74 and 26.3 build 272 / Java 25. No actual player joined. |
| M4 Velocity edition | PASS for listed API smoke | Netra Velocity 4.3.1 build 45 / Java 25 loaded and passed loopback API/backend-registry/cached OFFLINE checks. No backend login or modern forwarding handshake. |
| M5 runtime matrix | PARTIAL | Listed Paper and Velocity server runs succeeded. Real player join, Paper player-list population, forwarding handshake, and live backend transitions remain NOT RUN. |
| M6 QA/red-team/performance | PARTIAL | Static/code/red-team reports are available; a single eight-second loopback HTTP measurement completed after the Netra rename. DAST, fuzzing, sustained load/soak, tick impact, and comprehensive dependency vulnerability/license audit are NOT RUN. |
| M7 release/GitHub | PARTIAL | Apache-2.0 is included. The public repository is named `netra-api` and has the project description and topics set. Hosted CI run 47030499268 passed on `b15e05f` (build/test and OpenAPI validation). No tag or binary release exists; maintainer approval remains required. |

**Release verdict: NOT READY.** See `docs/reviews/RELEASE-GATE.md` for open gates. Local server binaries, JDKs, EULA files, worlds, API keys, and Velocity forwarding secrets must remain outside Git.
