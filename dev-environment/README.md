# Isolated test environment

Run `scripts/verify-toolchains.sh`, then `scripts/download-test-servers.sh`. Downloads are fetched only from official PaperMC Fill API URLs and checked against the API-provided SHA-256. Each server has a separate data directory under `servers/`, which is Git-ignored. Never place production credentials here.

The intended matrix is Paper 1.21.11, Paper 26.1.2 and latest stable Paper 26.x on their required JDKs, plus Velocity 4.3.1 on Java 25. Start scripts bind each server to loopback; configure `eula.txt` only for isolated local testing. A real player-list test is NOT_RUN until a protocol client connects. For Velocity network tests, provision a unique local forwarding secret separate from Netra API keys and keep backends firewalled.

Server instances and generated state are not committed. Consult `../docs/TESTING.md` and `../docs/COMPATIBILITY.md` for limitations.
