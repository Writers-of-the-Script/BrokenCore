package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.minecraft.core.BlockPos;

import java.util.function.Consumer;

public interface NeighborUpdatesDebugExt {
    void bc$forEachUpdatedPos(Consumer<BlockPos> output);
}
