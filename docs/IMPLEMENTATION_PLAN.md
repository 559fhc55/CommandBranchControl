# Implementation plan

## Implemented foundation
- Separate Fabric modules for Minecraft 1.21.11 and 26.1.2.
- Shared immutable command rule model, tokenizer, matcher, and rule set.
- Strict parser for CBC's supported TOML subset and atomic config snapshot store.
- Unit tests for selector/player-name matching and config parsing.
- Independent GitHub Actions build jobs; CI uses JDK 25 to run the current Loom plugin while 1.21.11 bytecode remains Java 21.

## Remaining before release
1. Connect ConfigStore to both Fabric entrypoints and register /cbc reload.
2. Integrate the rule matcher with Brigadier parse results and execution interception in each Minecraft version.
3. Cover nested execute/run, functions, and command blocks without creating bypasses.
4. Add dedicated-server integration tests for both versions.
5. Verify CI, package JARs and source archives, then publish a release.

The tokenizer is not a security boundary. Final runtime decisions must use Brigadier's parsed nodes and argument ranges.
