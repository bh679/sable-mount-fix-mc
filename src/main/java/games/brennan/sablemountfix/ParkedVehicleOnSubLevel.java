package games.brennan.sablemountfix;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Keeps a parked boat or minecart on a moving sub-level on the player's screen.
 *
 * <p><b>The bug:</b> Sable carries an entity as part of the entity's own movement. On the client a
 * boat or minecart nobody on this client is steering has no movement of its own: it only goes where
 * the server's position updates send it. The server sends those in the sub-level's coordinates, and
 * only when the vehicle moves on the sub-level, or every 3 seconds. So between updates the vehicle
 * stays where it was in the world while the sub-level drives on, then slides back when the next
 * update lands. On the server it never moved.</p>
 *
 * <p><b>The fix:</b> each update's spot is remembered in the sub-level's coordinates
 * ({@code mixin/ClientPacketListenerMixin}). After the vehicle's tick it is put where that spot is
 * now, from the same pose the sub-level's blocks are drawn with. A new spot is eased into over
 * {@link #EASE_TICKS} ticks, as vanilla does for any server move. Riders are seated by vanilla after
 * the vehicle's tick, so they follow.</p>
 *
 * <p>A vehicle this client steers is left alone: it moves itself, and Sable carries it.</p>
 */
@EventBusSubscriber(modid = SableMountFix.MOD_ID, value = Dist.CLIENT)
public final class ParkedVehicleOnSubLevel {

    /** Ticks a new spot is eased into: vanilla's own count for most entities. */
    static final int EASE_TICKS = 3;

    /** Where a vehicle is on its sub-level, in the sub-level's coordinates, and where it is heading. */
    record Spot(SubLevel subLevel, Vec3 current, Vec3 target, int ticksLeft) {

        Spot next() {
            return new Spot(subLevel, ease(current, target, ticksLeft), target, Math.max(0, ticksLeft - 1));
        }
    }

    /** Client thread only. Weak keys: an unloaded vehicle drops out without help. */
    private static final Map<Entity, Spot> SPOTS = new WeakHashMap<>();

    private ParkedVehicleOnSubLevel() {}

    /**
     * The server said where {@code entity} is. {@code position} is in a sub-level's coordinates when
     * the entity rides one, else in the world's.
     *
     * @param insideSubLevel Sable's mark for an entity that lives inside the sub-level's own space
     *                       instead of riding on it: Sable handles those itself
     */
    public static void onServerPosition(Entity entity, Vec3 position, boolean insideSubLevel) {
        if (!(entity instanceof VehicleEntity) || !entity.level().isClientSide) return;
        SubLevel subLevel = insideSubLevel || entity.isControlledByLocalInstance()
                ? null : Sable.HELPER.getContaining(entity.level(), position);
        if (subLevel == null || subLevel.isRemoved()) {
            SPOTS.remove(entity);
            return;
        }
        Spot known = SPOTS.get(entity);
        Vec3 current = known != null && known.subLevel() == subLevel
                ? known.current()
                : subLevel.logicalPose().transformPositionInverse(entity.position());
        SPOTS.put(entity, new Spot(subLevel, current, position, EASE_TICKS));
    }

    @SubscribeEvent
    public static void afterTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof VehicleEntity) || !entity.level().isClientSide) return;
        Spot spot = SPOTS.get(entity);
        if (spot == null) return;
        if (entity.isRemoved() || entity.isControlledByLocalInstance() || spot.subLevel().isRemoved()) {
            SPOTS.remove(entity);
            return;
        }
        Spot now = spot.next();
        SPOTS.put(entity, now);
        entity.setPos(now.subLevel().logicalPose().transformPosition(now.current()));
    }

    /** One tick of the way from {@code current} to {@code target}, arriving when {@code ticksLeft} runs out. */
    static Vec3 ease(Vec3 current, Vec3 target, int ticksLeft) {
        return ticksLeft <= 1 ? target : current.lerp(target, 1.0 / ticksLeft);
    }
}
