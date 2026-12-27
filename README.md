# Sable Mount Fix

A tiny NeoForge 1.21.1 fix mod for [Sable](https://modrinth.com/mod/sable).

**The problem:** get on a saddled horse, donkey or mule on a moving Sable structure and it won't go anywhere. Each step is pulled straight back.

**Why:** your game keeps a stored spot for every creature Sable carries and puts it back there every tick. That spot is only updated by the server, and Minecraft ignores the server's updates for a mount you are steering, so it never moves.

**The fix:** while you steer a mount, its stored spot follows it. It rides the way it does on solid ground, and the structure still carries it.

**Parked boats and minecarts:** leave one on a moving structure and on your screen it drifts back, then jumps forward, every few seconds. On the server it never moved: your game only hears where it is now and then, and nothing moves it in between. With the mod, your game keeps it on its spot as the structure moves. Whatever sits in it comes along.

**In multiplayer:** you see a moving structure slightly behind where the server has it, more so on a slow connection. Stand a mount against the rear wall and the server thinks the wall has hit it, so it keeps sending the mount back until the structure leaves without it. With the mod on the server too, it trusts the rider on a moving structure, as Sable already does for players on foot. Normal ground is checked as before.

## Install

Drop the jar in `mods/` alongside Sable `2.0.6` or newer. Players need it to ride, and to see parked boats and minecarts stay put. Add it to the server too, so mounts don't slide off in multiplayer.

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
