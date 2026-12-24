package net.thebrokenscript.brokencore.impl.mixin.client.features.render;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.thebrokenscript.brokencore.api.client.util.ClientMixinBridge;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(
        method = "renderLevel",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;resetProjectionMatrix(Lorg/joml/Matrix4f;)V", shift = At.Shift.AFTER)
    )
    public void bc$getTrueFov(
        DeltaTracker deltaTracker,
        CallbackInfo ci,
        @Local(ordinal = 0) double fov,
        @Local Camera camera,
        @Local(ordinal = 0) Matrix4f projMat
        ) {
        ClientMixinBridge.setTrueFov$net_thebrokenscript_brokencore_common(fov);
        ClientMixinBridge.setTrueCameraQuaternion$net_thebrokenscript_brokencore_common(new Quaternionf(camera.rotation()));
        ClientMixinBridge.setTrueWorldModelMat$net_thebrokenscript_brokencore_common(new Matrix4f(projMat));
    }

    @Inject(
        method = "renderLevel",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;prepareCullFrustum(Lnet/minecraft/world/phys/Vec3;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V")
    )
    public void bc$getTrueModelMat(
        DeltaTracker deltaTracker,
        CallbackInfo ci,
        @Local(ordinal = 1) Matrix4f modelMat
    ) {
        ClientMixinBridge.setTrueWorldModelMat$net_thebrokenscript_brokencore_common(modelMat);
    }
}
