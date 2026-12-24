package net.thebrokenscript.brokencore.api.client.gui.impl

interface Focusable {
    fun setFocused(focused: Boolean)
    fun isFocused(): Boolean
}