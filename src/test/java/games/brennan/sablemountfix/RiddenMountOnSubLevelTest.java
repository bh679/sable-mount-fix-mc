package games.brennan.sablemountfix;

import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.EntityStickExtension;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The stored spot must put a ridden mount back exactly where it already is, or it gets pulled about. */
class RiddenMountOnSubLevelTest {

    private static final double TINY = 1.0E-6;

    private static Pose3d subLevelAt(double x, double yaw) {
        Pose3d pose = new Pose3d();
        pose.position().set(x, 81.2, 3.5);
        pose.rotationPoint().set(20_481_032.5, 128.3, 20_556_806.5);
        pose.orientation().rotateY(yaw);
        return pose;
    }

    private static void assertSame(Vec3 expected, Vec3 actual) {
        assertEquals(expected.x, actual.x, TINY);
        assertEquals(expected.y, actual.y, TINY);
        assertEquals(expected.z, actual.z, TINY);
    }

    @Test
    void puttingTheMountBackOnItsSpotDoesNotMoveIt() {
        Vec3 mount = new Vec3(5863.4, 79.0, 2.75);
        for (double yaw : new double[] {0.0, Math.PI / 2, 0.3}) {
            Pose3d subLevel = subLevelAt(5860.0, yaw);
            assertSame(mount, subLevel.transformPosition(RiddenMountOnSubLevel.spotOnBoard(mount, subLevel)));
        }
    }

    @Test
    void theSpotFollowsTheMountNotJustTheSubLevel() {
        Pose3d subLevel = subLevelAt(5860.0, 0.0);
        Vec3 before = RiddenMountOnSubLevel.spotOnBoard(new Vec3(5863.0, 79.0, 3.0), subLevel);
        Vec3 after = RiddenMountOnSubLevel.spotOnBoard(new Vec3(5863.4, 79.0, 3.0), subLevel);
        assertEquals(0.4, after.x - before.x, TINY);
    }

    @Test
    void offASubLevelThereIsNoSpot() {
        assertNull(RiddenMountOnSubLevel.spotOnBoard(new Vec3(1.0, 64.0, 1.0), null));
    }

    /** Sable gives entities their stored spot through a mixin; without it the fix's cast would crash. */
    @Test
    void sableStillStoresASpotOnEntities() {
        assertTrue(EntityStickExtension.class.isAssignableFrom(Entity.class));
    }
}
