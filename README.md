# Sable Mount Fix

A tiny NeoForge 1.21.1 fix mod for [Sable](https://modrinth.com/mod/sable).

**The problem:** get on a saddled horse, donkey or mule on a moving Sable structure and it won't go anywhere. Each step is pulled straight back.

**Why:** your game keeps a stored spot for every creature Sable carries and puts it back there every tick. That spot is only updated by the server, and Minecraft ignores the server's updates for a mount you are steering, so it never moves.

**The fix:** while you steer a mount, its stored spot follows it. It rides the way it does on solid ground, and the structure still carries it.

## Install

Drop the jar in `mods/` alongside Sable `2.0.6` or newer. Only players need it: it does nothing on a server, and is safe to leave there.

No config, no commands, no network traffic. Safe to add or remove at any time.

## Modpack authors

Free to include: see [LICENSE](LICENSE) (PolyForm Shield 1.0.0). Sable is not bundled, so declare it as a dependency in your pack.

## Building

```bash
./gradlew build
scripts/verify-sable-targets.sh <sable jar>   # before raising sable_version
```

## Origin

Made for [Dungeon Train](https://github.com/bh679/dungeon-train-mc), and moved here so any Sable structure or modpack can use it.
