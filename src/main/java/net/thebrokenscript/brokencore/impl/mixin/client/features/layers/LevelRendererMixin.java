package net.thebrokenscript.brokencore.impl.mixin.client.features.layers;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.*;
import net.minecraft.world.phys.Vec3;
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow
    protected abstract void renderSectionLayer(
        RenderType renderType,
        double x,
        double y,
        double z,
        Matrix4f frustumMatrix,
        Matrix4f projectionMatrix
    );

    @Shadow @Final private RenderBuffers renderBuffers;

    @Inject(
        method = "renderLevel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderSectionLayer(Lnet/minecraft/client/renderer/RenderType;DDDLorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V",
            ordinal = 2,
            shift = At.Shift.AFTER
        )
    )
    public void bc$injectRenderTypes(
        DeltaTracker deltaTracker,
        boolean renderBlockOutline,
        Camera camera,
        GameRenderer gameRenderer,
        LightTexture lightTexture,
        Matrix4f frustumMatrix,
        Matrix4f projectionMatrix,
        CallbackInfo ci
    ) {
        Vec3 cam = camera.getPosition();

        double x = cam.x();
        double y = cam.y();
        double z = cam.z();

        for (var layer : BlockRenderLayers.layers.values()) {
            renderSectionLayer(layer, x, y, z, frustumMatrix, projectionMatrix);
        }
    }

    @Inject(
        method = "renderLevel",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch(Lnet/minecraft/client/renderer/RenderType;)V",
            ordinal = 2,
            shift = At.Shift.AFTER
        )
    )
    public void bc$endBatches(
        DeltaTracker deltaTracker,
        boolean renderBlockOutline,
        Camera camera,
        GameRenderer gameRenderer,
        LightTexture lightTexture,
        Matrix4f frustumMatrix,
        Matrix4f projectionMatrix,
        CallbackInfo ci
    ) {
        for (var layer : BlockRenderLayers.layers.values()) {
            renderBuffers.bufferSource().endBatch(layer);
        }
    }
}
