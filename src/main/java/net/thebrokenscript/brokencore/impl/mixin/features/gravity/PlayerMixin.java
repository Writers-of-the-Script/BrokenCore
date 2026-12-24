package net.thebrokenscript.brokencore.impl.mixin.features.gravity;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.impl.gravity.GravityCollision;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * FULL TRANSPARENCY DISCLOSURE
 * <p>
 * This code was created with the ***assistance*** of LLM tools.
 * No code was directly written by an LLM, and LLMs were only used to help me understand the math
 * and theory behind all this stuff, since it's something I didn't know before.
 * I essentially used an LLM as a research aid.
 * (3blue1brown videos were also used to help :D)
 * <p>
 * I understand everything going on in this code, and I wrote it myself after using an LLM for research.
 * This isn't vibe-coded.
 * <p>
 * - Redstone
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @WrapMethod(method = "canPlayerFitWithinBlocksAndEntitiesWhen")
    private boolean bc$gravityPoseFits(Pose pose, Operation<Boolean> original) {
        var player = (Player) (Object) this;
        var frame = ((EntityGravityExt) player).bc$getFrame();
        if (Math.abs(frame.x()) <= 1.0E-8 && Math.abs(frame.z()) <= 1.0E-8) return original.call(pose);

        var poseBounds = player.getDimensions(pose).makeBoundingBox(player.position());
        var body = GravityCollision.bodyFor(player, poseBounds, frame, 1.0E-6);
        return GravityCollision.canFit(player, body);
    }

    @WrapOperation(
        method = "travel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;"
        )
    )
    private Vec3 bc$readTravelVelocityVanillaFrame(Player instance, Operation<Vec3> original) {
        return ((EntityGravityExt) instance).bc$toVanilla(original.call(instance));
    }

    @WrapOperation(
        method = "travel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;getLookAngle()Lnet/minecraft/world/phys/Vec3;"
        )
    )
    private Vec3 bc$readTravelLookVanillaFrame(Player instance, Operation<Vec3> original) {
        return ((EntityGravityExt) instance).bc$toVanilla(original.call(instance));
    }

    @WrapOperation(
        method = "travel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"
        )
    )
    private void bc$writeSwimVelocityWorldFrame(Player instance, Vec3 velocity, Operation<Void> original) {
        original.call(instance, ((EntityGravityExt) instance).bc$toWorld(velocity));
    }

    @WrapOperation(
        method = "travel",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;setDeltaMovement(DDD)V")
    )
    private void bc$writeFlightVelocityWorldFrame(
        Player instance,
        double x,
        double y,
        double z,
        Operation<Void> original
    ) {
        var world = ((EntityGravityExt) instance).bc$toWorld(new Vec3(x, y, z));

        original.call(instance, world.x, world.y, world.z);
    }
}
