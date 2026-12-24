package net.thebrokenscript.brokencore.impl.debug.subscribers

import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions

enum class RemoteDebugSampleType(val subscription: DebugSubscription<*>) {
    TICK_TIME(DebugSubscriptions.DEDICATED_SERVER_TICK_TIME);
}
