# Threat Modeling Skill — evidence

**Skill:** `j4flmao/agent-skills/threat-modeling` — https://github.com/j4flmao/agent-skills (`skills/security/threat-modeling/SKILL.md`).

**Install:** `npx skills add https://github.com/j4flmao/agent-skills --skill threat-modeling`; INSTALLED. Revision `bee4cfce58544ee4cb602cd12a4be61ee8956886`; content hash `1a2d3eba1bd456b82fdd8b503537f5da16a746384ea97722c82f8acafb433952` in `skills-lock.json`.

**Invocation/scope:** Read and applied as STRIDE analysis to the system's API key file, loopback/reverse-proxy boundary, HTTP layer, snapshots, Paper scheduler/HTTP workers, Velocity/backend connections, build dependencies, and untrusted skill inputs. Local authorized test scope only.

**Output:** `docs/reviews/threat-model.md`; relevant risks/findings are tracked in `docs/reviews/red-team-report.md` and `docs/SECURITY.md`.

**Residuals:** Runtime listener property behavior, parser limits, full Velocity lifecycle, and adversarial load remain unresolved; do not treat the model as a security sign-off. Official PaperMC/Velocity documentation controls over skill guidance for APIs/configuration.
