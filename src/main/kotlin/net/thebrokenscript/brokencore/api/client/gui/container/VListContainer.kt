package net.thebrokenscript.brokencore.api.client.gui.container

import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractContainer
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import kotlin.math.max

class VListContainer(val padding: Int = 1) : AbstractContainer() {
    @Suppress("DuplicatedCode")
    override fun updateChildren() {
        var minHeight = 0
        var maxWidth = 0
        var lastHeight = 0
        forEachChild {
            if (it is AbstractGuiNode2D) {
                it.y = minHeight
                minHeight += it.h + padding
                maxWidth = max(maxWidth, it.w)
                lastHeight = it.h + padding
                it.w = w
            }
        }
        minHeight -= (padding * childCount()) + lastHeight
        this.minHeight = minHeight
        this.minWidth = maxWidth
    }
}