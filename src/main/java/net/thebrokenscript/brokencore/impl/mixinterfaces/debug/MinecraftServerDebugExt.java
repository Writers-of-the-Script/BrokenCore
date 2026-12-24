package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.thebrokenscript.brokencore.impl.debug.data.ChunkLoadStatusView;
import net.thebrokenscript.brokencore.impl.debug.subscribers.ServerDebugSubscribers;

public interface MinecraftServerDebugExt {
    ServerDebugSubscribers bc$debugSubscribers();

    ChunkLoadStatusView bc$createChunkLoadStatusView(final int radius);
}
