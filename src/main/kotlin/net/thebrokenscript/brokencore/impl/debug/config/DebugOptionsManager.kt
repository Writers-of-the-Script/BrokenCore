package net.thebrokenscript.brokencore.impl.debug.config

import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.impl.debug.util.debugOptions

object DebugOptionsManager {
    val options = mutableMapOf<String, Boolean>()
    val statuses = mutableMapOf<String, DebugTextStatus>()

    fun get(key: String, default: Boolean = false) = options.computeIfAbsent(key) { default }

    fun set(key: String, value: Boolean) {
        options[key] = value
        MC.debugOptions?.save()
    }

    fun toggle(key: String) = set(key, !get(key))

    fun getStatus(key: String, default: DebugTextStatus = DebugTextStatus.OFF) =
        statuses.computeIfAbsent(key) { default }

    fun setStatus(key: String, value: DebugTextStatus) {
        statuses[key] = value
        MC.debugOptions?.save()
    }
}