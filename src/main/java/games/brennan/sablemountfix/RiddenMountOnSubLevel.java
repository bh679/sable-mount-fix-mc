package games.brennan.sablemountfix;

import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.EntityStickExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Lets a player ride a saddled horse, donkey, mule or other living mount on a moving sub-level.
 *
 * <p><b>The bug:</b> on the client Sable keeps a stored on-board spot for every living entity but the
 * local player, and its {@code Entity.tick} hook puts the entity back there each tick. The spot is
 * only moved by the server's position packets. Vanilla ignores those for a mount this client steers,
 * which a saddle makes it do, so the spot froze and the mount was pulled back to where it was saddled
 * up, every tick.</p>
 *
 * <p><b>The fix:</b> just before the steered mount ticks, its stored spot is set to where it is now.
 * Sable's reset then moves it nowhere, but still counts it as on that sub-level, which is what makes
 * the sub-level carry it. Off a sub-level there is no spot to store.</p>
 *
 * <p>After the tick the packet baseline is set to the on-board position as well. Vanilla keeps it at
 * the mount's world position while steered, but Sable's server sends moves in the sub-level's own
 * coordinates, so the first moves after dismounting would land in the wrong frame.</p>
 *
 * <p>This relies on Sable's reset running in {@code Entity.tick}, ahead of the mount's own movement:
 * run {@code scripts/verify-sable-targets.sh} on any Sable bump. Setting the spot twice does no harm,
 * so running beside another copy of this fix is safe.</p>
 */
@EventBusSubscriber(modid = SableMountFix.MOD_ID, value = Dist.CLIENT)
public final class RiddenMountOnSubLevel {

    private RiddenMountOnSubLevel() {}

    @SubscribeEvent
    public static void beforeTick(EntityTickEvent.Pre event) {
        Entity entity = event.getEntity();
        if (!isSteeredMount(entity)) return;
        ((EntityStickExtension) entity).sable$setPlotPosition(spotOnBoard(entity.position(), poseUnder(entity)));
    }

    @SubscribeEvent
    public static void afterTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        if (!isSteeredMount(entity)) return;
        Vec3 spot = spotOnBoard(entity.position(), poseUnder(entity));
        if (spot != null) entity.syncPacketPositionCodec(spot.x, spot.y, spot.z);
    }

    /** Where {@code position} is in the sub-level's own coordinates; null when it is on none. */
    @Nullable
    static Vec3 spotOnBoard(Vec3 position, @Nullable Pose3dc pose) {
        return pose == null ? null : pose.transformPositionInverse(position);
    }

    @Nullable
    private static Pose3dc poseUnder(Entity entity) {
        SubLevel subLevel = Sable.HELPER.getTrackingSubLevel(entity);
        return subLevel == null || subLevel.isRemoved() ? null : subLevel.logicalPose();
    }

    /** Living mounts only: Sable stores a spot for nothing else. */
    private static boolean isSteeredMount(Entity entity) {
        if (!(entity instanceof LivingEntity) || !entity.level().isClientSide) return false;
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getControlledVehicle() == entity;
    }
}
