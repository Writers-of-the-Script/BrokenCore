package net.thebrokenscript.brokencore.impl.mixinterfaces.debug;

import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription;

import java.util.Set;

public interface ServerPlayerDebugExt {
    void bc$requestDebugSubscriptions(final Set<DebugSubscription<?>> subscriptions);

    Set<DebugSubscription<?>> bc$debugSubscriptions();

    Set<DebugSubscription<?>> bc$requestedDebugSubscriptions();
}
