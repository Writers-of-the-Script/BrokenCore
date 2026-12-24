package net.thebrokenscript.brokencore.impl.mixin.compat.iris;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.irisshaders.iris.pipeline.WorldRenderingPhase;
import net.minecraft.client.renderer.RenderType;
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(WorldRenderingPhase.class)
public class WorldRenderingPhaseMixin {
    @WrapMethod(method = "fromTerrainRenderType")
    private static WorldRenderingPhase bc$overrideTerrainRenderType(
        RenderType renderType,
        Operation<WorldRenderingPhase> original
    ) {
        var layerId = BlockRenderLayers.reverseLayers.get(renderType);

        if (layerId == null) return original.call(renderType);

        var meta = BlockRenderLayers.metadata.get(layerId);

        if (meta == null || meta.getMasquerade() == null) return original.call(renderType);

        return original.call(meta.getMasquerade().invoke());
    }
}
