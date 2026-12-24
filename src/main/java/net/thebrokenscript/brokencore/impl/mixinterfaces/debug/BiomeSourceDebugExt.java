package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Climate;

import java.util.function.BiConsumer;

public interface BiomeSourceDebugExt {
    void bc$addBetterDebugInfo(
        final BiConsumer<String, String> addFact,
        final BlockPos feetPos,
        final Climate.Sampler sampler
    );
}
