# Code Reviewing Skill — evidence

**Skill:** `alexandru/skills/code-reviewing` — https://github.com/alexandru/skills (`skills/engineering/code-reviewing/SKILL.md`).

**Install:** `npx skills add https://github.com/alexandru/skills --skill code-reviewing`; INSTALLED. Revision `7280ee74f91e101ba406be36dcd86279e2910a70`; hash `f511b99af6eb6374d4d8928bf899ddd7454a3a9efc4f42bfff91d4e62f01501a` in lockfile.

**Invocation/scope:** Applied during independent standards/spec review against the supplied master specification and project docs/source. Read the review Skill and `references/coding-standards.md`. A Git diff baseline did not exist when the independent review was performed; it was a current-tree review, not review of a PR.

**Output:** `docs/reviews/code-review-report.md`. Initial findings were updated after code changes: the auth-before-rate-limit test now exercises the fixed order, and OpenAPI lint has since passed. The report explicitly distinguishes no Git history from a patch review.

**Limit:** Review is not maintainer approval, CI workflow success on GitHub, or release approval.
