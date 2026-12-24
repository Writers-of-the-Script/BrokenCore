package net.thebrokenscript.brokencore.impl.mixin.client.features.cinematic;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.thebrokenscript.brokencore.api.client.cinematic.CinematicCamera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {

    @Inject(method = "getShadowRadius(Lnet/minecraft/world/entity/LivingEntity;)F", at = @At("HEAD"), cancellable = true)
    private void bc$removeShadow(LivingEntity entity, CallbackInfoReturnable<Float> cir) {
        if (entity == Minecraft.getInstance().player && CinematicCamera.shouldRenderBody()) cir.setReturnValue(0.0f);
    }
}
