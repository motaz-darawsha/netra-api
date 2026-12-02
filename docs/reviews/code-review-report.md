# Code review report — Netra API

**Date:** 2026-12-02. The independent review of source/specification was conducted before the project rename. The Netra package/class/plugin identity changes were followed by a clean build and local runtime smoke tests, but were not covered by a new independent line-by-line review. The original review was not a PR review or a comparison against a Git baseline. No finding was attributed to source based merely on suspicion.

## Standards

No confirmed findings within the reviewed scope. `.editorconfig`, `docs/`, and the smell-baseline rules in the code-reviewing Skill were reviewed. `AGENTS.md` and `CONTRIBUTING.md` were not present. Tests use the project's JUnit conventions, behavior-oriented names, and placement within the relevant unit.

## Specification and previous findings

The earlier review recorded three points that were later resolved or clarified. The updated paths below refer to the current Netra source; the original review happened before those path names existed.

### 1. [Medium — Resolved] Undocumented requests consumed the authorized clients' rate limit

**Current location:** `core/src/main/java/io/github/motazdarawsha/netra/core/ApiHttpServer.java`.

**Scenario/impact:** The previous ordering exposed authenticated requests to having their quota exhausted by requests without a bearer token. Authentication now precedes quota consumption. `unauthenticatedRequestsDoNotConsumeTrustedRateLimitAndTrustedBurstGets429` tests this behavior and passed in the Netra clean build.

**Status:** RESOLVED; regression test present.

### 2. [Medium — Resolved] The OpenAPI description did not clarify all responses

**Location:** `docs/openapi.yaml`.

**Scenario/impact:** Consumers might treat valid server responses as unknown. The contract was expanded to document paths and corresponding responses. Redocly CLI 2.86.0 lint passed on 2026-12-02; see the summary in `docs/TESTING.md`.

**Status:** RESOLVED at the syntax/lint level; no comprehensive automated contract test matching every platform/response was performed.

### 3. [Medium — Resolved] Velocity plugin creation failed because `@Inject` was missing

**Current location:** `velocity/src/main/java/io/github/motazdarawsha/netra/velocity/NetraVelocityPlugin.java`.

**Scenario/impact:** An earlier Velocity 4.3.1 load failed with a Guice message about the absence of an injectable constructor. `@Inject` was added; the build and the Netra Velocity plugin/API smoke test passed after the rename.

**Status:** RESOLVED for plugin loading and the tested REST routes. This does not demonstrate player login or a forwarding handshake.

## Review limitations

The original review read the user specification and `docs/ARCHITECTURE.md`, `docs/SECURITY.md`, `docs/COMPATIBILITY.md`, `docs/API.md`, `docs/openapi.yaml`, `docs/TESTING.md`, and `docs/SOURCES.md`, along with core, Paper, and Velocity sources. Official PaperMC compatibility/settings material, official Velocity configuration/modern-forwarding material, and OpenJDK `ServerConfig` source for `HttpServer` limits were consulted, together with links listed in `docs/SOURCES.md`.

This report does not cover GitHub CI, a complete dependency-license/vulnerability-database review, or every OpenAPI route across every platform version. JDK `HttpServer` properties are JVM-wide and may not take effect if `ServerConfig` is initialized first; the risk is recorded in `docs/SECURITY.md` and `docs/TESTING.md`.

**Summary:** No confirmed open finding remains within the original review scope; three previous issues were resolved/clarified and re-tested as recorded. This report is not maintainer approval or release sign-off.
