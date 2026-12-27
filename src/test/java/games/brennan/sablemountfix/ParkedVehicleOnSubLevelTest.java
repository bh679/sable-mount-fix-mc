package games.brennan.sablemountfix;

import dev.ryanhcode.sable.companion.math.Pose3d;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A parked vehicle must stay on its spot while the sub-level moves, and reach a new spot on time. */
class ParkedVehicleOnSubLevelTest {

    private static final double TINY = 1.0E-6;

    private static Pose3d subLevelAt(double x) {
        Pose3d pose = new Pose3d();
        pose.position().set(x, 81.2, 3.5);
        pose.rotationPoint().set(20_481_032.5, 128.3, 20_556_806.5);
        return pose;
    }

    private static ParkedVehicleOnSubLevel.Spot after(ParkedVehicleOnSubLevel.Spot spot, int ticks) {
        ParkedVehicleOnSubLevel.Spot now = spot;
        for (int i = 0; i < ticks; i++) now = now.next();
        return now;
    }

    @Test
    void aSettledVehicleMovesExactlyAsFarAsTheSubLevel() {
        Vec3 onBoard = new Vec3(20_481_016.88, 136.0, 20_509_704.5);
        ParkedVehicleOnSubLevel.Spot spot = after(new ParkedVehicleOnSubLevel.Spot(null, onBoard, onBoard, 0), 40);
        Vec3 before = subLevelAt(470.0).transformPosition(spot.current());
        Vec3 later = subLevelAt(476.0).transformPosition(spot.current());
        assertEquals(6.0, later.x - before.x, TINY);
        assertEquals(before.y, later.y, TINY);
        assertEquals(before.z, later.z, TINY);
    }

    @Test
    void aNewSpotIsReachedInTheEaseTicksAndNotBefore() {
        Vec3 from = new Vec3(10.0, 64.0, 5.0);
        Vec3 to = new Vec3(13.0, 64.0, 5.0);
        ParkedVehicleOnSubLevel.Spot spot = new ParkedVehicleOnSubLevel.Spot(null, from, to, ParkedVehicleOnSubLevel.EASE_TICKS);
        assertEquals(11.0, after(spot, 1).current().x, TINY);
        assertEquals(12.0, after(spot, 2).current().x, TINY);
        assertEquals(13.0, after(spot, 3).current().x, TINY);
        assertEquals(13.0, after(spot, 30).current().x, TINY);
    }

    @Test
    void easingWithNoTicksLeftIsTheTarget() {
        Vec3 to = new Vec3(13.0, 64.0, 5.0);
        assertEquals(to, ParkedVehicleOnSubLevel.ease(new Vec3(10.0, 64.0, 5.0), to, 0));
        assertEquals(to, ParkedVehicleOnSubLevel.ease(new Vec3(10.0, 64.0, 5.0), to, 1));
    }
}
