package net.thebrokenscript.brokencore.impl.mixin.features.chunkremover;

import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(ChunkAccess.class)
public interface ChunkAccessAccessor {
    @Accessor("heightmaps")
    Map<Heightmap.Types, Heightmap> brokencore_getHeightmaps();
}
