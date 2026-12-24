package net.thebrokenscript.brokencore.impl.mixin.compat.iris;

import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.irisshaders.iris.pipeline.programs.SodiumPrograms;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SodiumPrograms.class)
public interface SodiumProgramsAccessor {
    @Invoker("mapTerrainRenderPass")
    SodiumPrograms.Pass bc$mapTerrainRenderPass(TerrainRenderPass pass);
}
