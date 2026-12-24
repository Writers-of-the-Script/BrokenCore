package net.thebrokenscript.brokencore.api.client.gui.impl

interface Hoverable {
    var hovered: Boolean
    fun mouseEntered(mouseX: Int, mouseY: Int) {
        hovered = true
    }
    fun mouseExited(mouseX: Int, mouseY: Int) {
        hovered = false
    }
}