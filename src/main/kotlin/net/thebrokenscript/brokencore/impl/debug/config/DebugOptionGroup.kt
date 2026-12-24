package net.thebrokenscript.brokencore.impl.debug.config

import net.thebrokenscript.brokencore.api.dsl.void

class DebugOptionGroup(
    name: String,
    defaultEnabled: Boolean = false,
    val children: MutableMap<String, DebugOption> = mutableMapOf(),
    val texts: MutableMap<String, DebugTextOption> = mutableMapOf(),
) : DebugOption(name, defaultEnabled) {
    override var enabled: Boolean
        get() = DebugOptionsManager.get(name, defaultEnabled)
        set(value) = DebugOptionsManager.set(name, value).void()

    fun child(name: String, defaultEnabled: Boolean = false) =
        DebugOption("${this.name}.$name", defaultEnabled).also { children[name] = it }

    fun text(name: String, default: DebugTextStatus = DebugTextStatus.SHOW_FOR_SELECTED) =
        DebugTextOption("${this.name}.$name", default).also { texts[name] = it }

    override fun setDefault() {
        enabled = defaultEnabled

        for (child in children.values) child.setDefault()
        for (child in texts.values) child.setDefault()
    }
}
