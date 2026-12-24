package net.thebrokenscript.brokencore.api.client.gui.container

import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractContainer
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.impl.GuiElement
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class HBoxContainer(var padding: Int = 0, var fitHeight: Boolean = true) : AbstractContainer() {

    override fun updateChildren() {
        val elemWidth = ((w.toFloat() / max(childCount(), 1)) - if (w and 1 == 0) 1 else 0).toInt()
        var curPos = 0
        for (it in children) {
            if (it is AbstractGuiNode2D) {
                it.x = curPos
                curPos += elemWidth + padding
                minWidth = curPos
                minHeight = max(h, it.h)
                it.w = elemWidth - padding
                if (fitHeight) it.h = h
            }
        }
        minWidth -= padding
    }
}