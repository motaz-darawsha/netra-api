# ADR 0002: modules and version targets
Status: Accepted; limited compatibility smoke checks passed; broader matrix testing remains pending.

Keep `core` platform-independent and compiled to Java 21 bytecode. Compile `paper-1_21` against the timestamp-pinned official Paper API snapshot for 1.21.11 on JDK 21. Compile `paper-26` against the official stable Paper 26.1.2 build API on JDK 25. Compile Velocity independently against stable `velocity-api:4.3.1` on JDK 25. Paper and Velocity APIs are compile-only. Each module includes core classes in its artifact, so Paper and Velocity plugins install independently.

Official source verification found Paper server builds 1.21.11 build 132 and 26.1.2 build 74 in STABLE channel; these are exact observations at build time, not a guarantee they remain latest. Maven metadata returned the exact Paper 1.21.11 API timestamp `1.21.11-R0.1-20260511.115010-91`, and the 26.1.2 build artifact resolves as `26.1.2.build.74-stable`. Velocity runtime stable 4.3.1 is present in official metadata and `velocity-api:4.3.1` also resolves.

Paper 26.3 was listed as current stable at verification, while this artifact is compiled against 26.1.2. Runtime smoke testing on Paper 26.3 / Java 25 passed, as recorded in `docs/COMPATIBILITY.md`; the bounded check is not a guarantee for every patch release or adjacent server fork.
