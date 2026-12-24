package net.thebrokenscript.brokencore.api.client.gui.container

import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractContainer
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import kotlin.math.max

class HListContainer(val padding: Int = 1) : AbstractContainer() {
    @Suppress("DuplicatedCode")
    override fun updateChildren() {
        var minWidth = 0
        var maxHeight = 0
        var lastWidth = 0
        forEachChild {
            if (it is AbstractGuiNode2D) {
                it.x = minWidth
                minWidth += it.w + padding
                lastWidth = it.w
                maxHeight = max(maxHeight, it.h)
            }
        }
        minWidth -= (padding * childCount()) + lastWidth
        this.minWidth = minWidth
        this.minHeight = maxHeight
    }
}