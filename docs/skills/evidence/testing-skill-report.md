# Testing Skill — evidence

**Skill:** `tartinerlabs/skills/testing` — https://github.com/tartinerlabs/skills (installed from `plugins/tooling/skills/testing/SKILL.md`).

**Install:** `npx skills add https://github.com/tartinerlabs/skills --skill testing`; status INSTALLED. SHA `eff275de8e0e339ada79c51234d377d81c10e2df`; content hash `b687fd4786bc9b15bfc9da88de9697622e42aa9a061d4dc25653b152a5cbc1e0` per `skills-lock.json`.

**Invocation/scope:** Read and applied on 2026-12-01 while adding a low-diversity-key negative test and fixing the key-rotation fixture. Also reviewed testing rules in the preceding implementation cycle.

**References read:** `SKILL.md`, `rules/test-structure.md`, `rules/test-quality.md`. The skill's first-class language references do not cover Java; Gradle/JUnit project conventions were used.

**Outputs/requirements:** `core/src/test/java/io/github/motazdarawsha/netra/core/ApiKeyProviderTest.java`; `ApiHttpServerTest.java`; M8 key lifecycle and HTTP auth checks in the master specification. The full build command is `./gradlew --no-daemon --no-build-cache clean build --write-locks --write-verification-metadata sha256`; it completed successfully after these changes; see the refreshed Netra result in `docs/TESTING.md`. Raw terminal output is intentionally not committed.

**Conflict:** None with official technical sources. This is test-process guidance, not Java/Paper API authority.
