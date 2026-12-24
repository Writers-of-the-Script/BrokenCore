package net.thebrokenscript.brokencore.impl.mixin.client.features.cinematic;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.thebrokenscript.brokencore.api.client.cinematic.CinematicCamera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderHandsWithItems", at = @At("HEAD"), cancellable = true)
    private void bc$hideHandsWithBody(float partialTicks, PoseStack poseStack, MultiBufferSource.BufferSource buffer,
                                      LocalPlayer player, int light, CallbackInfo ci) {
        if (CinematicCamera.shouldHidePlayer(player)) ci.cancel();
    }
}