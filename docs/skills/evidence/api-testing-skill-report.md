# API Testing Skill — evidence

**Skill:** `naodeng/awesome-qa-skills/api-testing-en` — https://github.com/naodeng/awesome-qa-skills.

**Install:** Attempted `npx skills add https://github.com/naodeng/awesome-qa-skills --skill api-testing-en`; BLOCKED because the Skills CLI did not recognize this ID. No lock entry, revision, or content hash exists.

**Invocation:** NOT INVOKED; the skill was not installed. No report attributes tests to it.

**Local substitutes/evidence:** Project JUnit tests cover Bearer authorization, no query-token auth, GET-only methods, strict pagination and unknown query input, unknown paths, rate limiting and auth-before-limiter, backend players route, and key rotation. `docs/TESTING.md` summarizes the OpenAPI syntax/lint result. These are project tests, not evidence of Skill use.

**Limitations:** Contract-driven exhaustive cross-platform tests and fuzzing remain incomplete; see `docs/TESTING.md` and `docs/reviews/RELEASE-GATE.md`. No upstream Skill revision was recorded because installation failed.
