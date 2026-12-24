package net.thebrokenscript.brokencore.impl.mixin.client.features.post;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.PostChain;
import net.thebrokenscript.brokencore.api.client.shader.PostShaderManager;
import net.thebrokenscript.brokencore.api.client.shader.ShaderStage;
import net.thebrokenscript.brokencore.impl.compat.immersivePtl.ImmPtlCompat;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Shadow
    @Nullable
    private RenderTarget translucentTarget;

    @Shadow
    @Nullable
    private PostChain transparencyChain;

    @Inject(method = "renderLevel", at = @At("TAIL"))
    private void bc$processLevelStage(DeltaTracker deltaTracker, boolean renderBlockOutline,
                                      Camera camera, GameRenderer gameRenderer,
                                      LightTexture lightTexture, Matrix4f frustumMatrix,
                                      Matrix4f projectionMatrix, CallbackInfo ci) {
        if (ImmPtlCompat.isRenderingPortal()) return;
        var stages = PostShaderManager.INSTANCE.forStage(ShaderStage.LEVEL);
        if (!stages.iterator().hasNext()) return;

        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.getMainRenderTarget();

        RenderTarget depthSource = (this.transparencyChain != null && this.translucentTarget != null)
            ? this.translucentTarget
            : main;
        float time = deltaTracker.getGameTimeDeltaTicks();
        int depthTextureId = depthSource.getDepthTextureId();

        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.resetTextureMatrix();

        for (var chain : stages) {
            for (var pass : ((PostChainPassesAccessor) chain).brokencore$getPasses()) {
                pass.getEffect().setSampler("DiffuseDepthSampler", () -> depthTextureId);
            }
            chain.process(time);
        }

        RenderSystem.enableDepthTest();
        main.bindWrite(false);
    }
}
