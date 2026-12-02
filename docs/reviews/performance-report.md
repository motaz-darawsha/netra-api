# Limited HTTP performance measurement — Netra API

**Date:** 2026-12-02. **Status:** One successful preliminary measurement on loopback only; this is not a comprehensive load, soak, capacity, or production test.

## Setup and result

Paper 26.3 build 272 was run on Java 25 with `Netra-Paper-26.x.jar`. An eight-second benchmark sent `GET /api/v1/status` to `127.0.0.1` with four concurrent workers and no request body. The endpoint was protected by Bearer authentication through the smoke harness; the key value was not printed. The test host reported Linux 6.18.38+ on aarch64 and six CPUs.

The run made 23,977 requests: 297 returned HTTP 200, 23,680 returned HTTP 429, and there were no other statuses or transport errors. The successful-response rate was 37.12 per second. Response size was 237–239 bytes for HTTP 200 (mean 238.59) and 125 bytes for HTTP 429.

| Status | Count | p50 | p95 | p99 | Maximum |
|---|---:|---:|---:|---:|---:|
| 200 | 297 | 1.394 ms | 4.338 ms | 92.208 ms | 94.565 ms |
| 429 | 23,680 | 1.225 ms | 1.848 ms | 3.164 ms | 19.232 ms |

The rerunnable harness is `dev-environment/scripts/benchmark-paper-http.py`; it can be invoked through `dev-environment/scripts/smoke-paper.sh` for an isolated test server.

## Interpretation and limitations

Most requests received 429 because the test exceeded the configured rate limit. The total request count is therefore not successful throughput; 37.12/second is the number of HTTP 200 responses divided by the eight-second duration. The HTTP 200 percentiles are based on only 297 responses and include a tail near 95 ms, so they should not be generalized to other loads or deployments.

Heap measurements, thread counts, a dedicated CPU measurement, impact on tick/MSPT or world time, saturation, long-duration soak, and external-network behavior were not measured. This result does not establish maximum capacity, long-term stability, or production suitability. It is not attributed to a Skill and does not change the `NOT READY` release verdict.
