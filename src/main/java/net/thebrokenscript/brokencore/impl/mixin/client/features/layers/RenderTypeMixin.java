package net.thebrokenscript.brokencore.impl.mixin.client.features.layers;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.RenderType;
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers;
import net.thebrokenscript.brokencore.api.platform.PlatformRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(RenderType.class)
public class RenderTypeMixin {
    @Unique private static volatile ImmutableList<RenderType> bc$chunkLayers = null;
    @Unique private static volatile List<RenderType> bc$builtFrom = null;

    @ModifyReturnValue(method = "chunkBufferLayers", at = @At("RETURN"))
    private static List<RenderType> bc$overrideLayers(List<RenderType> base) {
        List<RenderType> custom = BlockRenderLayers.orderedLayers;
        if (custom.isEmpty()) return base;

        ImmutableList<RenderType> built = bc$chunkLayers;
        if (built != null && bc$builtFrom == custom) return built;

        int i = base.size();
        var builder = ImmutableList.<RenderType>builder().addAll(base);

        for (RenderType layer : custom) {
            PlatformRendering.Companion.setChunkLayerId(layer, i++);
            builder.add(layer);
        }

        built = builder.build();

        bc$chunkLayers = built;
        bc$builtFrom = custom;

        return built;
    }
}
