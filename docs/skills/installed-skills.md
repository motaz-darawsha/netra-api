# Installed Skills Log

Inventory date: 2026-12-01. Skill files and transferred materials were treated as untrusted inputs and were not given priority over the specification or official PaperMC/Velocity sources.

| Skill ID | Source / path | Status | commit / content hash | Note |
|---|---|---|---|---|
| `tartinerlabs/skills/testing` | https://github.com/tartinerlabs/skills ; `.agents/skills/testing/SKILL.md` | Installed and read | `eff275de8e0e339ada79c51234d377d81c10e2df` / `b687fd4786bc9b15bfc9da88de9697622e42aa9a061d4dc25653b152a5cbc1e0` | General testing rules were used; this Skill contains no Java-specific language guidance. |
| `naodeng/awesome-qa-skills/security-testing` | https://github.com/naodeng/awesome-qa-skills ; `.agents/skills/security-testing/SKILL.md` | Installed and read | `2dfe0f10badb26dd13313d9b1009f18c01f81c02` / `bc4aadec86295898e0f6c1e4c9bc38f834babdb0a7db05e90a61c1a920e282c2` | The Skill license is PolyForm Noncommercial 1.0.0; it was used here as part of non-commercial review/testing work. This does not grant a license to the project's outputs themselves. |
| `alexandru/skills/code-reviewing` | https://github.com/alexandru/skills ; `.agents/skills/code-reviewing/SKILL.md` | Installed and read | `7280ee74f91e101ba406be36dcd86279e2910a70` / `f511b99af6eb6374d4d8928bf899ddd7454a3a9efc4f42bfff91d4e62f01501a` | A baseline smell review, separate from specification conformance. |
| `j4flmao/agent-skills/threat-modeling` | https://github.com/j4flmao/agent-skills ; `.agents/skills/threat-modeling/SKILL.md` | Installed and read | `bee4cfce58544ee4cb602cd12a4be61ee8956886` / `1a2d3eba1bd456b82fdd8b503537f5da16a746384ea97722c82f8acafb433952` | STRIDE output is recorded in `docs/reviews/threat-model.md`. |
| `naodeng/awesome-qa-skills/api-testing-en` | https://github.com/naodeng/awesome-qa-skills | BLOCKED — CLI did not recognize Skill ID | Unavailable | It was not described as installed or used; REST tests were completed using the project's usual methodology. |
| `naodeng/awesome-qa-skills/performance-testing-en` | https://github.com/naodeng/awesome-qa-skills | BLOCKED — CLI did not recognize Skill ID | Unavailable | It was not described as installed or used; the limited measurement does not cover comprehensive load/soak testing. |

The four successful installation commands are documented in `skill-usage-ledger.md`. The unavailable API and performance names are documented there as BLOCKED. `skills-lock.json` is the source of SHA/commit values for the installed skills. There are no hidden reports or secrets in this log.
