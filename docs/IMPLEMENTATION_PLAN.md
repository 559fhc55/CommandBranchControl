# Implementation plan

## Completed foundation
- Separate Fabric module directories for 1.21.11 and 26.1.2.
- Shared immutable rule model and quote-/selector-aware tokenizer.
- Basic matcher with permission threshold, console bypass, and player-name/selector distinction.
- Example TOML configuration shape.
- Unit tests for the foundational matcher.
- Independent GitHub Actions build jobs.

## Remaining before a usable release
1. Implement TOML parsing, schema validation, and atomic configuration reload.
2. Integrate the matcher with Brigadier parsed command context for each Minecraft version.
3. Add a server-side execution guard covering direct commands and nested execution paths (functions, command blocks, and execute/run).
4. Register the cbc reload command, restricted to console and permission level 4, and log denied executions.
5. Add dedicated-server integration tests for both versions.
6. Verify CI builds, produce JARs and source archives, and publish a release.

## Important matching invariant
The standalone tokenizer is only a testable foundation, not the final security boundary. The runtime guard must use Brigadier parse results and node/argument ranges so literal player-name arguments are not confused with selectors and nested command execution cannot bypass a rule.
