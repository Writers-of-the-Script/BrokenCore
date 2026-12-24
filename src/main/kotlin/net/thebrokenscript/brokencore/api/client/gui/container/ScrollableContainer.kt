package net.thebrokenscript.brokencore.api.client.gui.container

import net.minecraft.client.gui.GuiGraphics
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractContainer
import net.thebrokenscript.brokencore.api.global.clamp
import net.thebrokenscript.brokencore.api.global.max
import net.thebrokenscript.brokencore.api.global.min
import net.thebrokenscript.brokencore.api.util.math.lerpi

class ScrollableContainer : AbstractContainer() {
    val inHorizontalBounds get() = minX >= 0 && maxX <= w
    val inVerticalBounds get() = minY >= 0 && maxY <= h

    var scrollX = 0f; set(v) {
        if (v != field) {
            field = v clamp 0f..1f
            updateChildren()
        }
    }
    var scrollY = 0f; set(v) {
        if (v != field) {
            field = v clamp 0f..1f
            updateChildren()
        }
    }
    var minX = 0; private set
    var minY = 0; private set
    var maxX = w; private set
    var maxY = h; private set

    override var w: Int
        get() = super.w
        set(v) {
            super.w = v
            if (w != maxX) updateChildArea()
        }
    override var h: Int
        get() = super.h
        set(v) {
            super.h = v
            if (h != maxY) updateChildArea()
        }

    init {
        enableChildClipping()
    }

    private fun updateChildArea() {
        minX = 0
        minY = 0
        maxX = w
        maxY = h
        forEachNode2d {
            minX = minX min it.x - it.xOffset
            minY = minY min it.y - it.yOffset
            maxX = maxX max it.x + it.w - it.xOffset
            maxY = maxY max it.y + it.h - it.yOffset
        }
    }


    override fun updateChildren() {

        updateChildArea()
        val xOfs = -lerpi(scrollX, minX, maxX)
        val yOfs = -lerpi(scrollY, minY, maxY)
        forEachNode2d {
            it.xOffset = xOfs
            it.yOffset = yOfs
        }
        enableChildClipping()
    }
}