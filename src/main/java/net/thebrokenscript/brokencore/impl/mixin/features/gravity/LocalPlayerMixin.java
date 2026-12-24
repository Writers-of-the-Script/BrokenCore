package net.thebrokenscript.brokencore.impl.mixin.features.gravity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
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
@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
    @WrapOperation(
        method = "aiStep",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"
        )
    )
    private void bc$writeFlyVelocityWorldFrame(LocalPlayer instance, Vec3 vec3, Operation<Void> original) {
        original.call(instance, ((EntityGravityExt) instance).bc$toWorld(vec3));
    }

    @WrapOperation(
        method = "aiStep",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;getDeltaMovement()Lnet/minecraft/world/phys/Vec3;"
        )
    )
    private Vec3 bc$readFlyVelocityVanillaFrame(LocalPlayer instance, Operation<Vec3> original) {
        // IT'S BEING DUMB AGAIN!!!
        // noinspection MixinExtrasOperationParameters
        return ((EntityGravityExt) instance).bc$toVanilla(original.call(instance));
    }
}
