package net.thebrokenscript.brokencore.impl.mixin.client.features.cinematic;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import net.thebrokenscript.brokencore.api.client.cinematic.ChaseCamera;
import net.thebrokenscript.brokencore.api.client.cinematic.CinematicCamera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void bc$fov(Camera camera, float partialTick, boolean useFovSetting,
                        CallbackInfoReturnable<Double> cir) {
        if (!useFovSetting) return;

        double offset = Math.clamp(CinematicCamera.fov() + ChaseCamera.fov(), -1.0, 3.0);
        if (offset == 0.0) return;

        cir.setReturnValue(cir.getReturnValue() + offset);
    }

    @WrapOperation(
        method = "renderLevel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lcom/mojang/blaze3d/vertex/PoseStack;F)V"
        )
    )
    private void bc$applyWorldBob(GameRenderer instance,
                                  PoseStack poseStack,
                                  float partialTick,
                                  Operation<Void> original) {
        if (CinematicCamera.replacesViewBob()) {
            CinematicCamera.applyViewBob(poseStack, partialTick, false);
        } else {
            original.call(instance, poseStack, partialTick);
        }
    }

    @WrapOperation(
        method = "renderItemInHand",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;bobView(Lcom/mojang/blaze3d/vertex/PoseStack;F)V"
        )
    )
    private void bc$syncHandBob(GameRenderer instance,
                                PoseStack poseStack,
                                float partialTick,
                                Operation<Void> original) {
        if (CinematicCamera.replacesViewBob()) {
            CinematicCamera.applyViewBob(poseStack, partialTick, true);
        } else {
            original.call(instance, poseStack, partialTick);
        }
    }

    @ModifyExpressionValue(
        method = "renderItemInHand",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"
        )
    )
    private boolean bc$cancelHandRender(boolean firstPerson) {
        return firstPerson && !CinematicCamera.shouldRenderBody();
    }
}
