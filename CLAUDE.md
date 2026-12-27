# Product Engineer: Sable Mount Fix

<!-- Source: github.com/bh679/claude-templates/templates/engineering/product/CLAUDE.md (adapted for a NeoForge sibling mod) -->

## Project Overview

- **Project:** Sable Mount Fix. Saddled mounts can be ridden on moving Sable sub-levels. Sibling of Dungeon Train (`bh679/dungeon-train-mc`), bundled inside it via jarJar.
- **Mod Loader:** NeoForge 1.21.1, Java 21.
- **Key Dependency:** Sable, minimum `[2.0.6,)`, never bundled (PolyForm Shield).
- **GitHub Project:** https://github.com/users/bh679/projects/16 (shared with Dungeon Train)

## How it works

Three parts that work alone, each with the cause and the fix in its javadoc. No packets or config.

- `RiddenMountOnSubLevel` (client, no mixin): the mount can be ridden.
- `ParkedVehicleOnSubLevel` + `mixin/ClientPacketListenerMixin` (client): a boat or minecart nobody on this client steers stays on its spot on screen.
- `MountMoveCheck` + `mixin/ServerGamePacketListenerImplMixin` (server): the server doesn't put it back when it and the rider see the sub-level in different places.

**On every Sable bump:** run `scripts/verify-sable-targets.sh <sable jar>`, then ride a saddled horse on a moving sub-level and park a boat on one. If Sable fixes this itself, retire the mod.

## Standards and gates

Follows `bh679/claude-templates` rules. All changes go through Gate 1 (plan), Gate 2 (test), Gate 3 (merge), per `.claude/gates/`.

- **Gate 2:** `./gradlew build`, the script above, then ride a mount on a **moving** sub-level, and on a dedicated server through a 100 ms delay, walking into the rear wall.
- **Gate 3:** PR, green CI, squash-merge after approval, then a manual MINOR bump of `mod_version` on main.
- **Release:** `gh workflow run release.yml -f tag=v<version>`. Never `git tag` by hand. Then raise `sablemountfix_version` in Dungeon Train. Never rename the jar: Dungeon Train finds it by name.

## Build

Gradle needs JDK 21: `JAVA_HOME=~/.gradle/jdks/eclipse_adoptium-21-aarch64-os_x.2/jdk-21.0.11+10/Contents/Home ./gradlew build`.
