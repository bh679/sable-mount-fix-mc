package games.brennan.sablemountfix.mixin;

import dev.ryanhcode.sable.mixinterface.entity.entities_stick_sublevels.packet_mixin.PacketActuallyInSubLevelExtension;
import games.brennan.sablemountfix.ParkedVehicleOnSubLevel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tells {@link ParkedVehicleOnSubLevel} each spot the server sends for an entity. Both hooks run
 * after vanilla (and Sable) have handled the packet, on the client thread only: off it, vanilla
 * leaves the method early to run it again there.
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

    @Shadow
    private ClientLevel level;

    @Inject(method = "handleMoveEntity", at = @At("TAIL"))
    private void sablemountfix$noteMove(ClientboundMoveEntityPacket packet, CallbackInfo ci) {
        if (level == null || !packet.hasPosition()) return;
        Entity entity = packet.getEntity(level);
        if (entity == null || entity.isControlledByLocalInstance()) return;
        // Vanilla has just made the packet's spot the base its next move is measured from.
        Vec3 spot = entity.getPositionCodec().decode(0L, 0L, 0L);
        ParkedVehicleOnSubLevel.onServerPosition(entity, spot, sablemountfix$insideSubLevel(packet));
    }

    @Inject(method = "handleTeleportEntity", at = @At("TAIL"))
    private void sablemountfix$noteTeleport(ClientboundTeleportEntityPacket packet, CallbackInfo ci) {
        if (level == null) return;
        Entity entity = level.getEntity(packet.getId());
        if (entity == null) return;
        Vec3 spot = new Vec3(packet.getX(), packet.getY(), packet.getZ());
        ParkedVehicleOnSubLevel.onServerPosition(entity, spot, sablemountfix$insideSubLevel(packet));
    }

    @Unique
    private static boolean sablemountfix$insideSubLevel(Object packet) {
        return packet instanceof PacketActuallyInSubLevelExtension marked && marked.sable$isActuallyInSubLevel();
    }
}
