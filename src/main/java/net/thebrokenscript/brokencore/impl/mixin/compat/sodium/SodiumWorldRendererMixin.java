package net.thebrokenscript.brokencore.impl.mixin.compat.sodium;

import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import net.minecraft.client.renderer.RenderType;
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers;
import net.thebrokenscript.brokencore.impl.compat.sodium.BCPasses;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
    value = SodiumWorldRenderer.class,
    priority = 980
)
public class SodiumWorldRendererMixin {
    @Shadow private RenderSectionManager renderSectionManager;

    @Inject(
        method = "drawChunkLayer",
        at = @At("HEAD")
    )
    public void bc$injectPasses(
        RenderType renderLayer,
        ChunkRenderMatrices matrices,
        double x,
        double y,
        double z,
        CallbackInfo ci
    ) {
        var layers = BlockRenderLayers.reverseLayers;
        var passes = BCPasses.get();

        if (layers.containsKey(renderLayer)) {
            renderSectionManager.renderLayer(matrices, passes.get(layers.get(renderLayer)), x, y, z);
        }
    }
}
