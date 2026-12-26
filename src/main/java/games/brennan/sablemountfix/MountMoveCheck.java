package games.brennan.sablemountfix;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.world.entity.Entity;

/**
 * Lets a mount stay on a moving sub-level when the rider and the server see it in slightly different places.
 *
 * <p><b>The bug:</b> a rider's game sends where the mount is in the world, and the server replays that
 * move to check it. But the rider always sees the sub-level a little behind where the server has it, by
 * more on a slow connection or a slow server. For a mount against the rear wall, the server's wall is
 * already where the mount is, so the replay pushes it away, and the server puts it back to an old spot
 * in the world. That spot falls further behind each tick, until the sub-level has left without it.</p>
 *
 * <p><b>The fix:</b> on a sub-level, the "moved wrongly" and "moved too quickly" checks are skipped, as
 * Sable already does for a player on foot. The check that a mount is not inside ordinary world blocks
 * still runs, and off a sub-level nothing changes.</p>
 */
public final class MountMoveCheck {

    private MountMoveCheck() {}

    public static boolean isOnSubLevel(Entity mount) {
        SubLevel subLevel = Sable.HELPER.getTrackingSubLevel(mount);
        return subLevel != null && !subLevel.isRemoved();
    }

    /** Vanilla's limit, or no limit at all on a sub-level. */
    public static double limit(double vanilla, boolean onSubLevel) {
        return onSubLevel ? Double.POSITIVE_INFINITY : vanilla;
    }
}
