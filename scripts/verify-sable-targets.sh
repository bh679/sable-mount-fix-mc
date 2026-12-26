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
