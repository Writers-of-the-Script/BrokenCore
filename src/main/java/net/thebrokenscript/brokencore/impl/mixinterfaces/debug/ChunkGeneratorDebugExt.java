package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.RandomState;

import java.util.function.BiConsumer;

public interface ChunkGeneratorDebugExt {
    void bc$addBetterDebugScreenInfo(
        final BiConsumer<String, String> addFact,
        final RandomState random,
        final BlockPos pos
    );
}
