package net.thebrokenscript.brokencore.impl.mixin.compat.sodium;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.thebrokenscript.brokencore.impl.compat.sodium.BCPasses;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DefaultTerrainRenderPasses.class)
public class DefaultTerrainPassesMixin {
    @Definition(
        id = "TerrainRenderPass", type = TerrainRenderPass.class
    )
    @Expression("new TerrainRenderPass[]{?, ?, ?}")
    @ModifyExpressionValue(
        method = "<clinit>", at = @At("MIXINEXTRAS:EXPRESSION")
    )
    private static TerrainRenderPass[] bc$addCustom(TerrainRenderPass[] original) {
        return ArrayUtils.addAll(original, BCPasses.get().values().toArray(TerrainRenderPass[]::new));
    }
}
