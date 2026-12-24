package net.thebrokenscript.brokencore.impl.mixin.client.features.post;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.thebrokenscript.brokencore.api.client.event.RenderEvents;
import net.thebrokenscript.brokencore.api.client.shader.PostShaderManager;
import net.thebrokenscript.brokencore.api.client.shader.ShaderStage;
import net.thebrokenscript.brokencore.api.event.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
	@Unique
	private boolean brokencore$hasInitialized = false;

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V"))
    private void bc$addPostShaders(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        brokencore$hasInitialized = true;
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.resetTextureMatrix();
        float time = deltaTracker.getGameTimeDeltaPartialTick(false);
        GameEvent.call(RenderEvents.POST_RENDER, new RenderEvents.PostRender(RenderSystem.getModelViewMatrix(), deltaTracker));
        for (var chain : PostShaderManager.INSTANCE.forStage(ShaderStage.WORLD)) {
            chain.process(time);
        }
        Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void bc$addOverlayPostShaders(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        if (!renderLevel) return;
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.resetTextureMatrix();
        float time = deltaTracker.getGameTimeDeltaPartialTick(false);
        for (var shader : PostShaderManager.INSTANCE.forStage(ShaderStage.OVERLAY)) {
            shader.process(time);
        }
        Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    @Inject(method = "resize", at = @At("HEAD"))
    private void onResize(int width, int height, CallbackInfo ci) {
        if (brokencore$hasInitialized) {
            for (var postShader : PostShaderManager.INSTANCE) {
                postShader.resize(width, height);
            }
        }
    }
}
