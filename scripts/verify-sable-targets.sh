#!/usr/bin/env bash
# Checks the Sable internals this fix relies on still exist in a Sable jar.
# Usage: scripts/verify-sable-targets.sh <sable-jar>
set -euo pipefail
JAR="${1:?usage: verify-sable-targets.sh <sable-jar>}"
WORK="$(mktemp -d)"
trap 'rm -r "$WORK"' EXIT
unzip -qo "$JAR" -d "$WORK"
STICK=dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.EntityStickExtension
MIXIN=dev.ryanhcode.sable.mixin.entity.entities_stick_sublevels.EntityMixin

fail() { echo "MISSING: $1" >&2; exit 1; }

javap -cp "$WORK" "$STICK" | grep -F 'sable$setPlotPosition' >/dev/null || fail "$STICK :: sable\$setPlotPosition"
echo "ok: the stored spot can still be set"

# The reset the fix works around: injected at the end of Entity.tick, moving the entity to its spot.
HOOK="$(javap -v -p -cp "$WORK" "$MIXIN" | awk '/ void sable\$updateSubLevelPosition\(/{on=1} on{print} on&&/RuntimeVisibleAnnotations/{seen=1} on&&seen&&/^$/{exit}')"
for want in 'method=["tick"]' 'value="RETURN"' 'sable$plotPosition' 'setPos'; do
  grep -F "$want" <<<"$HOOK" >/dev/null || fail "$MIXIN :: the Entity.tick reset ($want). Re-check the fix by hand: it may no longer be needed, or no longer work."
done
echo "ok: Sable still resets entities to their stored spot at the end of Entity.tick"

# On the server the fix does for mounts what Sable does for players on foot. If Sable starts handling
# mounts itself, the two would overlap.
SERVER="$(javap -v -p -cp "$WORK" dev.ryanhcode.sable.mixin.entity.entity_sublevel_collision.ServerGamePacketListenerImplMixin \
  dev.ryanhcode.sable.mixin.entity.entities_stick_sublevels.player.ServerGamePacketListenerImplMixin)"
grep -F 'handleMovePlayer' <<<"$SERVER" >/dev/null || fail "Sable's own handling of players on foot. Re-check MountMoveCheck by hand."
HANDLES_MOUNTS="$(grep -rlF 'handleMoveVehicle' "$WORK" --include='*.class' || true)"
if [ -n "$HANDLES_MOUNTS" ]; then echo "Sable now handles mounts itself: $HANDLES_MOUNTS. MountMoveCheck may no longer be needed." >&2; exit 1; fi
echo "ok: Sable still lets players on foot through the server's move check, and leaves mounts to us"

# Parked boats and minecarts: the fix reads Sable's mark on entity position packets, and stands in for
# a client-side carry Sable does not do. If Sable starts keeping a spot for them, the two would overlap.
MARK=dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.packet_mixin.PacketActuallyInSubLevelExtension
javap -cp "$WORK" "$MARK" | grep -F 'sable$isActuallyInSubLevel' >/dev/null || fail "$MARK :: sable\$isActuallyInSubLevel"
CLIENT=dev.ryanhcode.sable.mixin.entity.entities_stick_sublevels.ClientPacketListenerMixin
javap -c -p -cp "$WORK" "$CLIENT" | grep -F 'instanceof' | grep -F 'LivingEntity' >/dev/null \
  || fail "$CLIENT :: the living-only stored spot. Sable may now carry boats and minecarts itself: re-check ParkedVehicleOnSubLevel by hand."
echo "ok: Sable still keeps a client-side spot for living entities only, and marks packets from inside a sub-level"
