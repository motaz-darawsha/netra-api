# Defensive red-team review — Netra API

**Updated:** 2026-12-03. The independent source review was performed before the project rename. On 2026-12-02, the clean build, Paper/Velocity loopback smoke tests, API lint, and bounded HTTP measurement were rerun against Netra artifacts. The rename changed package, class, artifact, descriptor, and plugin-ID names; no API behavior was intentionally changed. No fresh independent source review, DAST, or adversarial runtime campaign was performed after the rename. Hosted CI run [47030499268](https://github.com/motaz-darawsha/netra-api/actions/runs/47030499268) passed build/test and OpenAPI validation on `b15e05f`; these checks are not a security assessment. All runtime tests used isolated local servers; no public address or third party was tested, and no secret values were disclosed.

## Current conclusion

There is no confirmed open Critical or High finding within the reviewed scope. Important verification gaps prevent security sign-off or declaring release readiness: JVM-wide `HttpServer` parser/connection properties, no player or forwarding-handshake test, and no DAST, fuzzing, slow-client/queue-saturation, or soak testing. This is a limited defensive review, not a DAST certification or release approval.

The initial review recorded two items requiring correction: authenticated-client rate-limit exhaustion due to authentication ordering and a suspected unreachable Velocity backend-player route. The first was fixed and covered by a regression test. The second was a false positive resolved by an empty-route runtime smoke test.

## Findings and follow-up

### RT-01 — Unauthenticated requests consumed the quota limiter intended for authenticated clients

- **Current assessment:** RESOLVED; no open finding.
- **Historical context:** The earlier implementation consumed rate limit before authentication, which could temporarily deny service if the listener was reachable.
- **Fix/evidence:** Bearer validation now precedes consumption of the authenticated quota. `unauthenticatedRequestsDoNotConsumeTrustedRateLimitAndTrustedBurstGets429` covers this behavior. The test passed in the Netra clean build; see `docs/TESTING.md`. Smoke tests also cover 401 responses and disallowed methods.
- **Remaining:** Queue saturation and slow-client behavior have not been tested under adversarial runtime conditions.

### RT-02 — Velocity `/servers/{serverName}/players` route

- **Current assessment:** FALSE POSITIVE from static inspection; no open finding within the tested scenario.
- **Historical context:** Path-splitting analysis was read as rejecting three segments.
- **Corrected evidence:** The Netra Velocity smoke on 4.3.1 build 45 confirms backend registration and discovery, a response from the empty backend-player route, cached health `OFFLINE`, and POST rejection. Results are summarized in `docs/TESTING.md`.
- **Remaining:** No player connected, so actual backend player data and forwarding-handshake behavior were not tested. The smoke test does not establish that all OpenAPI responses/routes match on every platform version.

### RT-03 — JDK `HttpServer` settings and HTTP resources not fully verified

- **Severity:** Medium (incomplete verification, no confirmed exploit).
- **Scenario/impact:** Some parser properties and connection/request limits are JVM-wide; another component may have initialized `ServerConfig` before the plugin. Slow-client timeouts and rejection of a saturated queue were not tested.
- **Mitigation/evidence:** This limitation is documented in `docs/SECURITY.md` and `docs/TESTING.md`. The server applies a bounded executor/queue and rate limiter, but this does not prove every JDK limit is effective per plugin.
- **Status:** OPEN AS VERIFICATION GAP; compatible verification across Java and platform versions is required before sign-off.

## Reviewed controls and tests

The Netra build reports 14 JUnit tests with no failures, errors, or skips. Project tests cover missing/wrong/query tokens, GET-only methods, unknown routes, strict pagination and backend-player routing, authentication-before-rate-limit, and key rotation. The key provider rejects low-entropy material. No key value is displayed or quoted here.

The Netra Paper smoke passed on Paper 1.21.11 build 132/Java 21, Paper 26.1.2 build 74/Java 25, and Paper 26.3 build 272/Java 25. Velocity 4.3.1 build 45/Java 25 passed the limited plugin/API/backend checks. Detailed assertions and limits are in `docs/TESTING.md` and `docs/COMPATIBILITY.md`.

One eight-second loopback measurement was run after the rename. It recorded 23,977 requests to `GET /api/v1/status` with four workers, including 297 HTTP 200 and 23,680 HTTP 429 responses. It was rate-limit dominated, not a comprehensive denial-of-service test; details are in `docs/reviews/performance-report.md`.

## Not performed

DAST, fuzzing, slow-client tests, queue/worker saturation, soak or long-duration load, and tick/MSPT measurement were not performed. No Minecraft player connected; there was no modern forwarding handshake to Paper, live backend login, or complete OFFLINE/ONLINE/STALE transition test. A comprehensive dependency vulnerability/license audit was not performed. Hosted CI run 47030499268 passed build/test and OpenAPI validation only; it did not perform these missing security or integration checks. This report is not security sign-off; the release gate remains **NOT READY**.
