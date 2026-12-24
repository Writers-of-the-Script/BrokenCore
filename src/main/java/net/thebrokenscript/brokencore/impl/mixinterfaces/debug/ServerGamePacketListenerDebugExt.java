package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription;

import java.util.Set;

public interface ServerGamePacketListenerDebugExt {
    void bc$handleDebugSubscriptionRequest(final Set<DebugSubscription<?>> subscriptions);
}
