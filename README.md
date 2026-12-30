# CommandBranchControl (CBC)

Fabric server-side command branch permissions for Minecraft Java Edition.

**Development status:** the initial project foundation and standalone rule-matching core are committed. The command-execution hook, production TOML loader, reload command, and dedicated-server integration tests are not complete. This is not yet a usable release JAR.

## Target versions
- Minecraft 1.21.11 — isolated obfuscated-era build.
- Minecraft 26.1.2 — isolated unobfuscated build using Mojang names.

## Layout
- common/: shared rule model, tokenizer, matcher, and core tests.
- fabric-1.21.11/: 1.21.11 Fabric adapter.
- fabric-26.1.2/: 26.1.2 Fabric adapter.
- .github/workflows/: independent CI build jobs.

## Planned behavior
Granular branch blocking; permission levels 1–4; console bypass; TOML config at config/commandbranchcontrol.toml; cbc reload; denial logs; parsed-branch-aware matching.

Use JDK 21 for 1.21.11 and JDK 25 for 26.1.2. JAR releases will only be published after CI and server integration tests pass.

See docs/IMPLEMENTATION_PLAN.md. License: MIT.
