package net.thebrokenscript.brokencore.impl.mixin.compat.iris;

import net.irisshaders.iris.mixin.LevelRendererAccessor;
import net.irisshaders.iris.shadows.ShadowRenderer;
import net.irisshaders.iris.uniforms.CameraUniforms;
import net.minecraft.client.Camera;
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers;
import net.thebrokenscript.brokencore.impl.compat.sodium.BCPasses;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ShadowRenderer.class, remap = false)
public abstract class ShadowRendererCustomLayersMixin {
    @Unique
    private static final String RENDER_LAYER =
        "Lnet/irisshaders/iris/mixin/LevelRendererAccessor;invokeRenderSectionLayer(Lnet/minecraft/client/renderer/RenderType;DDDLorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V";

    @Inject(method = "renderShadows", at = @At(value = "INVOKE", target = RENDER_LAYER, ordinal = 2, shift = At.Shift.AFTER))
    private void bc$opaqueCustomLayers(LevelRendererAccessor levelRenderer, Camera playerCamera, CallbackInfo ci) {
        bc$drawCustomLayers(levelRenderer, false);
    }

    @Inject(method = "renderShadows", at = @At(value = "INVOKE", target = RENDER_LAYER, ordinal = 3, shift = At.Shift.AFTER))
    private void bc$translucentCustomLayers(LevelRendererAccessor levelRenderer, Camera playerCamera, CallbackInfo ci) {
        bc$drawCustomLayers(levelRenderer, true);
    }

    @Unique
    private static void bc$drawCustomLayers(LevelRendererAccessor levelRenderer, boolean translucent) {
        if (BlockRenderLayers.layers.isEmpty()) return;

        Vector3d cam = CameraUniforms.getUnshiftedCameraPosition();
        var passes = BCPasses.get();

        for (var entry : BlockRenderLayers.layers.entrySet()) {
            var pass = passes.get(entry.getKey());
            if (pass == null || pass.isTranslucent() != translucent) continue;

            levelRenderer.invokeRenderSectionLayer(
                entry.getValue(), cam.x, cam.y, cam.z, ShadowRenderer.MODELVIEW, ShadowRenderer.PROJECTION
            );
        }
    }
}
