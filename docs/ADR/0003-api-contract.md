# ADR 0003: API contract and snapshot publication

Status: Accepted; OpenAPI lint passed; runtime parity partially tested, with exhaustive contract tests remaining.

Use `/api/v1`, bearer authentication for protected GET routes and minimal unauthenticated liveness/readiness checks. Responses are JSON envelopes with `observedAt`, `generatedAt`, `dataAgeMs` and `freshness`. Only UUID, username and known Velocity backend are exposed for players. Pagination is limit 1–100 and offset 0–100000. Velocity server selection is by registered server name, never by raw address. Health is a cached server-list ping, not application health.

Platform collectors transform runtime values into immutable records and publish them atomically. HTTP workers never invoke platform APIs. The shared OpenAPI 3.1 document is `docs/openapi.yaml`; Redocly CLI 2.86.0 lint passed on 2026-12-02. Unit and smoke tests exercise the documented implementation, but exhaustive route/response parity testing remains outstanding.
