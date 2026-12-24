package net.thebrokenscript.brokencore.impl.mixin.client.features.cinematic;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.renderer.LevelRenderer;
import net.thebrokenscript.brokencore.api.client.cinematic.CinematicCamera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @ModifyExpressionValue(
        method = "renderLevel",
        at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Camera;isDetached()Z")
    )
    private boolean bc$renderLocalPlayer(boolean detached) {
        return detached || CinematicCamera.shouldRenderBody();
    }
}
