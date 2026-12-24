package net.thebrokenscript.brokencore.impl.mixin.client.features.cinematic;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.api.client.cinematic.CinematicCamera;
import net.thebrokenscript.brokencore.impl.internal.PortalInternalClientAPI;
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.EntityGravityExt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {

    @ModifyExpressionValue(
        method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
        at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getViewVector(F)Lnet/minecraft/world/phys/Vec3;"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getDeltaMovementLerped(F)Lnet/minecraft/world/phys/Vec3;")
        }
    )
    private Vec3 bc$gravityLocalFlightVector(Vec3 world, @Local(argsOnly = true) AbstractClientPlayer player) {
        var gravity = (EntityGravityExt) player;

        var frame = gravity.bc$getFrame();

        if (Math.abs(frame.x()) <= 1.0E-8 && Math.abs(frame.z()) <= 1.0E-8) return world;

        return gravity.bc$toVanilla(world);
    }

    @Unique private static final float BC_BACK_OFFSET = 0.25f;
    @Unique private boolean bc$pushed;

    @Unique private static final float BC_MODEL_EYE_HEIGHT = 1.62f;

    @Unique
    private static void bc$applyOffset(AbstractClientPlayer player, float partialTicks, PoseStack poseStack) {
        float bodyYaw = Mth.rotLerp(partialTicks, player.yBodyRotO, player.yBodyRot);
        double rad = Math.toRadians(bodyYaw);

        float back = BC_BACK_OFFSET;
        float up = 0f;

        if (player.isFallFlying()) {
            float t = player.getFallFlyingTicks() + partialTicks;
            float f3 = Mth.clamp(t * t / 100.0F, 0.0F, 1.0F);
            float theta = (float) Math.toRadians(f3 * (-90.0F - player.getViewXRot(partialTicks)));

            float h = BC_MODEL_EYE_HEIGHT * player.getScale();
            back += -h * Mth.sin(theta);
            up = player.getEyeHeight() - h * Mth.cos(theta);
        }

        poseStack.translate(Math.sin(rad) * back, up, -Math.cos(rad) * back);
    }

    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At("HEAD"))
    private void tbs$offsetBack(AbstractClientPlayer player, float entityYaw, float partialTicks,
                                PoseStack poseStack, MultiBufferSource buffer, int light, CallbackInfo ci) {
        bc$pushed = false;
        if (CinematicCamera.shouldHidePlayer(player)) {
            poseStack.pushPose();
            bc$applyOffset(player, partialTicks, poseStack);
            bc$pushed = true;
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At("RETURN"))
    private void bc$popOffset(AbstractClientPlayer entity, float entityYaw, float partialTicks,
                              PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (bc$pushed) {
            poseStack.popPose();
            bc$pushed = false;
        }
    }

    @Inject(method = "setModelProperties", at = @At("TAIL"))
    private void bc$hideHeadWhenCinematic(AbstractClientPlayer clientPlayer, CallbackInfo ci) {
        if (CinematicCamera.shouldHidePlayer(clientPlayer)
            && !PortalInternalClientAPI.internalIsPortalRendering()) {
            PlayerModel<AbstractClientPlayer> model = ((PlayerRenderer) (Object) this).getModel();
            model.head.visible = false;
            model.hat.visible = false;
        }
    }
}
