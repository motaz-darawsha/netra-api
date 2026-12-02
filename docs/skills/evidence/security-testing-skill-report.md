# Security Testing Skill — evidence

**Skill:** `naodeng/awesome-qa-skills/security-testing` — https://github.com/naodeng/awesome-qa-skills (`skills/en/testing-types/security-testing/SKILL.md`).

**Install:** `npx skills add https://github.com/naodeng/awesome-qa-skills --skill security-testing`; INSTALLED. Revision `2dfe0f10badb26dd13313d9b1009f18c01f81c02`; hash `bc4aadec86295898e0f6c1e4c9bc38f834babdb0a7db05e90a61c1a920e282c2` in `skills-lock.json`.

**Invocation/scope:** Read and applied during defensive local-only review on 2026-11-30 and resumed on 2026-12-01. Allowed target was project code and isolated loopback tests; no third-party/public target, destructive test, or secret disclosure.

**References read:** `SKILL.md`, `prompts/security-testing.md`, `references/domain-decision-example.md`. No conversion script or active scanner was run.

**Outputs/requirements:** `docs/reviews/red-team-report.md`, `docs/reviews/threat-model.md`, and regression tests in `core/src/test/...`. The previous rate-limit starvation risk was fixed by authenticating before consuming the authorized-client rate-limit bucket and by a regression test. API-key file validation gained low-diversity rejection and associated tests.

**Limits/status:** This is not a DAST certification. HTTP parser/resource limits and plugin lifecycle have not had comprehensive adversarial runtime testing. Skill is licensed PolyForm Noncommercial 1.0.0; use here was for non-commercial project work. The project's Apache-2.0 license is separate and does not relicense the Skill.
