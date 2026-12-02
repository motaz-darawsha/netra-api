## Change summary

Describe the change and link its requirement, issue, or ADR.

## Verification

- [ ] `./gradlew --no-daemon clean build`
- [ ] `npx --yes @redocly/cli@2.86.0 lint docs/openapi.yaml` when the contract changes
- [ ] Relevant Paper/Velocity runtime checks are recorded in `docs/COMPATIBILITY.md`
- [ ] Security and privacy implications reviewed; no secrets, server files, or test data added
- [ ] Compatibility, changelog, and release gate updated as applicable

## Evidence and limitations

List commands, outcomes, evidence paths, and any tests not run. Do not claim runtime compatibility from compilation alone.
