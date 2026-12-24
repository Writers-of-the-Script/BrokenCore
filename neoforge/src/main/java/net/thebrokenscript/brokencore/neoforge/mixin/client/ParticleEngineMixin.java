package net.thebrokenscript.brokencore.neoforge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.culling.Frustum;
import net.thebrokenscript.brokencore.impl.mixinterfaces.ParticleRenderBoundsExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.RenderBoundsModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin implements ParticleRenderBoundsExt {

    @ModifyExpressionValue(method = "render(Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/culling/Frustum;Ljava/util/function/Predicate;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/culling/Frustum;isVisible(Lnet/minecraft/world/phys/AABB;)Z"), remap = false)
    private boolean bc$applyRenderBoundsModifier(boolean original, @Local(argsOnly = true) float partialTicks, @Local Particle particle, @Local(argsOnly = true) Frustum frustum) {
        final var e = (ParticleRenderBoundsExt)particle;
        RenderBoundsModifier modifier = e.bc$getRenderBoundsModifier();
        if (modifier != null) {
            return frustum.isVisible(modifier.modify(partialTicks));
        }
        return original;
    }
}
