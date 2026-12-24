package net.thebrokenscript.brokencore.impl.debug.config

import net.thebrokenscript.brokencore.api.dsl.void

open class DebugOption(
    open val name: String,
    open val defaultEnabled: Boolean = false,
) : Defaulted {
    open var enabled: Boolean
        get() = DebugOptionsManager.get(name, defaultEnabled)
        set(value) = DebugOptionsManager.set(name, value).void()

    override fun setDefault() {
        enabled = defaultEnabled
    }
}
