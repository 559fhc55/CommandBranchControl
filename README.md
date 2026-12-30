# CommandBranchControl (CBC)

Fabric server-side command branch permissions for Minecraft Java Edition.

**Development status:** foundational project structure and rule-matching core only. The command-execution hook, TOML loader, reload command, and runtime tests are not complete. Do not use this as a production release yet.

## Target versions
- Minecraft 1.21.11 — isolated obfuscated-era build.
- Minecraft 26.1.2 — isolated unobfuscated build using Mojang names.

## Layout
- `common/`: shared immutable rule model and matcher.
- `fabric-1.21.11/`: 1.21.11 Fabric adapter.
- `fabric-26.1.2/`: 26.1.2 Fabric adapter.
- `.github/workflows/`: independent CI build jobs.

## Planned features
Granular branch blocking; permission levels 1–4; console bypass; TOML config at `config/commandbranchcontrol.toml`; `/cbc reload`; denial logs; parsed-branch-aware matching.

Use JDK 21 for 1.21.11 and JDK 25 for 26.1.2. JAR releases will only be published after CI and server integration tests pass.

License: MIT. See [LICENSE](LICENSE).
