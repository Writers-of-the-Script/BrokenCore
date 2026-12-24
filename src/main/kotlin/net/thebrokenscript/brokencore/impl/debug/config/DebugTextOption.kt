package net.thebrokenscript.brokencore.impl.debug.config

import net.thebrokenscript.brokencore.api.dsl.void

class DebugTextOption(
    val name: String,
    val default: DebugTextStatus = DebugTextStatus.SHOW_FOR_SELECTED,
) : Defaulted {
    var status: DebugTextStatus
        get() = DebugOptionsManager.getStatus(name, default)
        set(value) = DebugOptionsManager.setStatus(name, value).void()

    override fun setDefault() {
        status = default
    }
}
