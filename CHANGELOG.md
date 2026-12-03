# Changelog

## 1.0.0 — 2026-12-03 (limited preview)

- First versioned source and binary release of the read-only Netra API plugins for Paper and Velocity.
- Includes Paper 1.21.11 and Paper 26.x artifacts, plus a Velocity 4.x artifact; see the compatibility guide for exact observed runtimes and limits.
- CI build, unit tests, OpenAPI lint, and the documented limited loopback smoke checks passed.
- This is a limited preview, not a production-readiness claim. Real-player connectivity, modern forwarding, live backend login and complete health transitions, DAST/fuzz/soak testing, tick-impact testing, comprehensive dependency auditing, and maintainer sign-off remain incomplete. The release gate remains NOT READY.

## Earlier development

- Initial Netra repository skeleton, immutable snapshot core, bearer-key persistence, bounded HTTP API, Paper and Velocity adapters, OpenAPI contract, and security documentation.
