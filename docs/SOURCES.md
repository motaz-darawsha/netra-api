# Source verification log

Verified 2026-11-30. Sources were checked before dependency/version selection.

- Paper Java requirements: https://docs.papermc.io/paper/getting-started/
- Paper build/API setup: https://docs.papermc.io/paper/dev/project-setup/
- Paper Fill API: https://docs.papermc.io/misc/downloads-api/ and https://fill.papermc.io/v3/projects/paper/versions/1.21.11/builds and https://fill.papermc.io/v3/projects/paper/versions/26.1.2/builds
- Paper API Maven metadata: https://repo.papermc.io/repository/maven-public/io/papermc/paper/paper-api/maven-metadata.xml
- Velocity Java FAQ: https://docs.papermc.io/velocity/faq/
- Velocity plugin development: https://docs.papermc.io/velocity/dev/creating-your-first-plugin/
- Velocity official downloads: https://papermc.io/downloads/velocity
- Velocity API metadata: https://repo.papermc.io/repository/maven-public/com/velocitypowered/velocity-api/maven-metadata.xml
- Java 21 API and Java 25 API: https://docs.oracle.com/en/java/javase/21/docs/api/jdk.httpserver/module-summary.html and https://docs.oracle.com/en/java/javase/25/docs/api/jdk.httpserver/com/sun/net/httpserver/HttpServer.html
- OpenJDK archive: https://jdk.java.net/archive/ ; Temurin official API: https://api.adoptium.net/v3/assets/latest/25/hotspot?architecture=aarch64&image_type=jdk&os=linux
- Gradle JVM compatibility: https://docs.gradle.org/current/userguide/compatibility.html
- Gradle 9.9.3 distribution/checksum: https://services.gradle.org/distributions/gradle-9.9.3-bin.zip.sha256
- OWASP REST guidance: https://cheatsheetseries.owasp.org/cheatsheets/REST_Security_Cheat_Sheet.html
- HTTP semantics RFC 9110: https://www.rfc-editor.org/rfc/rfc9110
- Bearer tokens RFC 6750: https://www.rfc-editor.org/rfc/rfc6750

Exact endpoint values and observed checksums are recorded in `COMPATIBILITY.md`. Maven dependency resolution and test-server runtime verification are tracked separately from source inspection.

## Dependency verification sources (2026-12-03)

- Gradle 9.9.3 dependency locking, including project-scoped `ignoredDependencies`: https://docs.gradle.org/9.9.3/userguide/dependency_locking.html
- The 19 dependency-metadata hashes added after the first hosted CI run were calculated from artifacts under Maven Central's `https://repo.maven.apache.org/maven2/` and matched the repository's published `.sha256` sidecars where available. Four artifacts had no SHA-256 sidecar; their bytes were compared exactly with `https://maven-central.storage-download.googleapis.com/maven2/` before recording the calculated SHA-256 values in `gradle/verification-metadata.xml`.
- Gradle verification metadata docs: https://docs.gradle.org/9.9.3/userguide/dependency_verification.html


## Sources re-checked during final review (2026-11-30)

- Velocity configuration reference (official): https://docs.papermc.io/velocity/configuration/
- Velocity setup and Java 25/stable release guidance (official): https://docs.papermc.io/velocity/getting-started/
- Velocity modern forwarding setup (official): https://docs.papermc.io/velocity/player-information-forwarding/
- Velocity default TOML template at official PaperMC repository commit `300f5d0`: https://raw.githubusercontent.com/PaperMC/Velocity/300f5d0/proxy/src/main/resources/default-velocity.toml (config version observed: `2.9`; the file is treated as a config reference, not downloaded server code).
- Paper 26.1 versioning announcement: https://papermc.io/news/26-1/
- JDK 21 `ServerConfig` source for JDK HttpServer process-wide parser/timeout properties: https://github.com/openjdk/jdk21u/blob/master/src/jdk.httpserver/share/classes/sun/net/httpserver/ServerConfig.java
- Redocly CLI documentation: https://redocly.com/docs/cli ; CI pins `@redocly/cli@2.86.0`.
- GitHub Actions official release pages used for immutable CI pins: https://github.com/actions/checkout/releases (v7.0.1, `3d3c42e5aac5ba805825da76410c181273ba90b1`); https://github.com/actions/setup-java/releases (v6.3.0, `d1374f8ac74474200d16ef8ecee22c7ae7a51880`); https://github.com/actions/setup-node/releases/tag/v7.1.0 (v7.1.0, `949feb2413d6458794dcd2491c4babbbce0c15c1`).

OpenAPI 3.1 lint was rerun with Redocly CLI 2.86.0 on 2026-12-02 after the Netra rename; its result is summarized in `docs/TESTING.md`. Raw terminal output is intentionally not committed. Runtime details and resulting limits are recorded in `docs/SECURITY.md` and `docs/COMPATIBILITY.md`.


## Documentation site and visual identity (2026-12-03)

- Bilingual Netra documentation is published from the separate `motaz-darawsha/netra-api-docs` repository: https://motaz-darawsha.github.io/netra-api-docs/ and https://motaz-darawsha.github.io/netra-api-docs/ar/.
- User-selected visual reference: https://raw.githubusercontent.com/VoltAgent/awesome-design-md/refs/heads/main/design-md/apple/DESIGN.md ; independent adaptation only, not Apple-affiliated. Reference repository license: https://github.com/VoltAgent/awesome-design-md/blob/main/LICENSE .
- Frontend design skill source used from skills.sh: https://github.com/anthropics/skills/tree/main/skills/frontend-design .
- Official PaperMC and Velocity logomark use terms: https://docs.papermc.io/misc/assets/ . The docs site uses neither project's logo.
- GitHub Pages custom workflow guidance: https://docs.github.com/en/pages/getting-started-with-github-pages/using-custom-workflows-with-github-pages .
