package net.thebrokenscript.brokencore.impl.debug.util

import net.minecraft.server.level.ServerLevel
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription

interface DebugValueSource {
    @Suppress("FunctionName")
    fun `bc$registerDebugValues`(level: ServerLevel, registration: Registration)

    interface Registration {
        fun <T> register(subscription: DebugSubscription<T>, getter: ValueGetter<T>)
    }

    fun interface ValueGetter<T> {
        fun get(): T?
    }
}
