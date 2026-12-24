package net.thebrokenscript.brokencore.impl.mixin.compat.iris;

import com.bawnorton.mixinsquared.TargetHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.irisshaders.iris.pipeline.WorldRenderingPhase;
import net.irisshaders.iris.pipeline.WorldRenderingPipeline;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
    value = LevelRenderer.class,
    priority = 1500
)
public class IrisLevelRendererMixinMixin {
    @TargetHandler(
        mixin = "net.irisshaders.iris.mixin.MixinLevelRenderer",
        name = "iris$beginTerrainLayer"
    )
    @WrapOperation(
        method = "@MixinSquared:Handler",
        at = @At(
            value = "INVOKE",
            target = "Lnet/irisshaders/iris/pipeline/WorldRenderingPhase;fromTerrainRenderType(Lnet/minecraft/client/renderer/RenderType;)Lnet/irisshaders/iris/pipeline/WorldRenderingPhase;"
        )
    )
    public WorldRenderingPhase bc$stopIrisBeingAnnoying(
        RenderType renderType,
        Operation<WorldRenderingPhase> original
    ) {
        var layerId = BlockRenderLayers.reverseLayers.get(renderType);

        if (layerId == null) return original.call(renderType);

        var meta = BlockRenderLayers.metadata.get(layerId);

        if (meta == null || meta.getMasquerade() == null) return null;

        return original.call(meta.getMasquerade().invoke());
    }

    @TargetHandler(
        mixin = "net.irisshaders.iris.mixin.MixinLevelRenderer",
        name = "iris$beginTerrainLayer"
    )
    @WrapOperation(
        method = "@MixinSquared:Handler",
        at = @At(
            value = "INVOKE",
            target = "Lnet/irisshaders/iris/pipeline/WorldRenderingPipeline;setPhase(Lnet/irisshaders/iris/pipeline/WorldRenderingPhase;)V"
        )
    )
    public void bc$stopIrisBeingAnnoyingEnd(WorldRenderingPipeline instance, WorldRenderingPhase phase, Operation<Void> original) {
        if (instance != null && phase != null) original.call(instance, phase);
    }
}
