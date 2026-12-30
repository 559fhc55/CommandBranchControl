# CommandBranchControl (CBC)

A Fabric server-side mod for granular command-branch permission rules.

## Supported targets
- Minecraft 1.21.11 (Java 21 bytecode; build runs on Java 25 for the current Loom release).
- Minecraft 26.1.2 (Java 25).

Each target is an isolated Gradle project because the mapping and permission APIs differ across the game versions.

## Current development status

Implemented in source:
- Shared immutable command rules and matcher.
- TOML configuration subset parser with validation.
- Atomic config reload store: a failed parse does not replace the active configuration.
- Fabric entrypoints, `/cbc reload`, and a Mixin execution guard for Brigadier command parse results.
- Permission checks based on the post-1.21.11 PermissionSet API.
- Unit tests for player-name versus selector matching and configuration parsing.

**Not yet release-ready:** CI must pass on both targets, and the Mixin must be tested on dedicated servers. In particular, nested command execution, command blocks, functions, RCON/console source identity, and version-specific runtime behavior still require integration testing. No release JAR is published yet.

## Build
Use JDK 25 and Gradle 9.9.4 to run the current Loom plugin. The 1.21.11 module compiles with Java release 21; the 26.1.2 module compiles with Java release 25.

From the repository root:
```sh
gradle -p fabric-1.21.11 build
gradle -p fabric-26.1.2 build
```

## Configuration
On first server start, CBC creates `config/commandbranchcontrol.toml`. Edit it and run `/cbc reload` from the server console or an owner-level operator.

The parser currently supports the documented `[general]`, `[[rules]]`, and `[rules.argument_matchers]` sections. It is a constrained TOML subset, not a complete TOML implementation.

See [the implementation plan](docs/IMPLEMENTATION_PLAN.md). License: MIT.
