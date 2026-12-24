package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.jetbrains.annotations.Nullable;

public interface ChunkMapDebugExt {
    @Nullable ChunkStatus bc$getLatestStatus(final long key);
}
