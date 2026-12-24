package net.thebrokenscript.brokencore.impl.mixin.compat.sodium;

import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.DefaultMaterials;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material;
import net.minecraft.client.renderer.RenderType;
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers;
import net.thebrokenscript.brokencore.impl.compat.sodium.BCMaterials;
import net.thebrokenscript.brokencore.impl.mixin.client.features.render.RenderStateShardAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DefaultMaterials.class)
public class DefaultMaterialsMixin {
    @Inject(
        method = "forRenderLayer",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void bc$injectRenderLayer(RenderType layer, CallbackInfoReturnable<Material> cir) {
        var mats = BCMaterials.get();
        var layers = BlockRenderLayers.reverseLayers;
        var layersByName = BlockRenderLayers.reverseLayersByName;
        var name = ((RenderStateShardAccessor) layer).bc$getName();

        if (layers.containsKey(layer) && mats.containsKey(layers.get(layer))) {
            var mat = mats.get(layers.get(layer));

            if (mat != null) {
                cir.setReturnValue(mat);
            } else {
                throw new IllegalStateException("Missing material for render layer: " +
                                                name +
                                                " (" +
                                                layers.get(layer) +
                                                ") | " +
                                                mats.size() +
                                                " materials loaded");
            }
        } else if (layersByName.containsKey(name)) {
            var mat = mats.get(layersByName.get(name));

            if (mat != null) {
                cir.setReturnValue(mat);
            } else {
                throw new IllegalStateException("Missing material for render layer: " +
                                                name +
                                                " (" +
                                                layersByName.get(name) +
                                                ") | " +
                                                mats.size() +
                                                " materials loaded");
            }
        }
    }
}
