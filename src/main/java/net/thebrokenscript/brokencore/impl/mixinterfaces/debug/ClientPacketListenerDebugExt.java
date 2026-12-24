package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess;
import net.thebrokenscript.brokencore.impl.debug.info.DebugBlockValue;
import net.thebrokenscript.brokencore.impl.debug.info.DebugChunkValue;
import net.thebrokenscript.brokencore.impl.debug.info.DebugEntityValue;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubEvent;

public interface ClientPacketListenerDebugExt {
    void bc$handleDebugChunkValue(final DebugChunkValue data);

    void bc$handleDebugBlockValue(final DebugBlockValue data);

    void bc$handleDebugEntityValue(final DebugEntityValue data);

    void bc$handleDebugEvent(final DebugSubEvent<?> event);

    DebugValueAccess bc$createDebugValueAccess();
}
