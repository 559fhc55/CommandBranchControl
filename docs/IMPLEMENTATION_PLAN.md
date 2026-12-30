# Implementation plan

## Source implementation completed
- Separate Fabric projects for Minecraft 1.21.11 and 26.1.2.
- Shared immutable rule model, tokenizer, matcher, and rule set.
- Supported TOML subset parser with validation and atomic reload store.
- Fabric entrypoints and `/cbc reload`.
- Mixin guard at the Brigadier command execution boundary, using parsed node ranges rather than a raw prefix-only test.
- Permission thresholds adapted to Minecraft's PermissionSet / PermissionCheck API.
- Unit tests for the core rule matcher and configuration parser.

## Validation still required
1. Get both GitHub Actions jobs green.
2. Fix any compile or Mixin target incompatibilities discovered by CI.
3. Run both builds on dedicated servers and verify denied and allowed cases.
4. Verify nested `execute run`, functions, command blocks, and RCON/console handling.
5. Add tests for multi-rule combinations and additional argument predicates.
6. Package and publish the two JARs and source archive only after successful validation.

## Security and matching notes
The guard reads Brigadier parsed-node ranges. This preserves the distinction between a player-name target and selectors such as `@a` or `@e`, and makes nested literal paths expressible. The standalone tokenizer remains a core-test helper, not the runtime security boundary.

The configuration parser intentionally accepts only the schema documented in the example file; unsupported TOML constructs fail with a line-numbered error.
