package net.thebrokenscript.brokencore.impl.mixin.client.features.cinematic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.thebrokenscript.brokencore.api.client.cinematic.CinematicCamera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {

    @Unique
    private boolean bc$hideHead;

    @Inject(
        method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
        at = @At("HEAD"))
    private void bc$captureHide(PoseStack poseStack, MultiBufferSource buffer, int light,
                                 LivingEntity entity, float limbSwing, float limbSwingAmount,
                                 float partialTicks, float ageInTicks, float netHeadYaw, float headPitch,
                                 CallbackInfo ci) {
        bc$hideHead = entity instanceof AbstractClientPlayer p && CinematicCamera.shouldHidePlayer(p);
    }

    @Inject(
        method = "setPartVisibility(Lnet/minecraft/client/model/HumanoidModel;Lnet/minecraft/world/entity/EquipmentSlot;)V",
        at = @At("TAIL"))
    private void bc$hideHeadPart(HumanoidModel<?> model, EquipmentSlot slot, CallbackInfo ci) {
        if (bc$hideHead && slot == EquipmentSlot.HEAD) {
            model.head.visible = false;
            model.hat.visible = false;
        }
    }
}