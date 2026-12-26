package games.brennan.sablemountfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import games.brennan.sablemountfix.MountMoveCheck;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * Stops the server putting a ridden mount back because the sub-level is not where the rider saw it.
 * See {@link MountMoveCheck} for why.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    /** The limit for "moved too quickly!". */
    @ModifyExpressionValue(
            method = "handleMoveVehicle",
            at = @At(value = "CONSTANT", args = "doubleValue=100.0", ordinal = 0))
    private double sablemountfix$speedLimit(double limit) {
        return MountMoveCheck.limit(limit, MountMoveCheck.isOnSubLevel(player.getRootVehicle()));
    }

    /** The replayed move can itself put the mount on or off a sub-level, so look both sides of it. */
    @WrapOperation(
            method = "handleMoveVehicle",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V"))
    private void sablemountfix$noteSubLevel(Entity mount, MoverType type, Vec3 move, Operation<Void> original,
                                            @Share("onSubLevel") LocalBooleanRef onSubLevel) {
        boolean before = MountMoveCheck.isOnSubLevel(mount);
        original.call(mount, type, move);
        onSubLevel.set(before || MountMoveCheck.isOnSubLevel(mount));
    }

    /** The limit for "moved wrongly!": the first 0.0625 after the replayed move. The others are hitbox margins. */
    @ModifyExpressionValue(
            method = "handleMoveVehicle",
            slice = @Slice(from = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V")),
            at = @At(value = "CONSTANT", args = "doubleValue=0.0625", ordinal = 0))
    private double sablemountfix$wrongMoveLimit(double limit, @Share("onSubLevel") LocalBooleanRef onSubLevel) {
        return MountMoveCheck.limit(limit, onSubLevel.get());
    }
}
