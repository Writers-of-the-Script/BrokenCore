package net.thebrokenscript.brokencore.api.client.gui.container

import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractContainer
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.impl.GuiElement
import kotlin.math.max
import kotlin.math.min

class VBoxContainer(var padding: Int = 0, var fitWidth: Boolean = true) : AbstractContainer() {
    override fun updateChildren() {
        val elemHeight = h / max(childCount(), 1)
        var curPos = 0
        for (it in children) {
            if (it is AbstractGuiNode2D) {
                it.y = curPos
                curPos += elemHeight + padding
                minWidth = max(w, it.w)
                minHeight = curPos
                it.h = elemHeight - padding * if (h and 1 != 0) 2 else 1
                if (fitWidth) it.w = w
            }
        }
        minWidth -= padding
    }
}