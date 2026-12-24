package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public interface CollectingNeighborUpdaterDebugExt {
    void bc$setDebugListener(final @Nullable Consumer<BlockPos> debugListener);
}
