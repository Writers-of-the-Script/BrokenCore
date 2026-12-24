package net.thebrokenscript.brokencore.api.client.gui.abstr

import net.thebrokenscript.brokencore.api.client.gui.impl.GuiElement

abstract class AbstractContainer : AbstractGuiNode2D() {
    override var w: Int; get() = super.w; set(v) {
        super.w = v
        updateChildren()
    }
    override var h: Int; get() = super.h; set(v) {
        super.h = v
        updateChildren()
    }

    fun <T : GuiElement> addChildInit(child: T) = super.addChild(child)


    override fun <T : GuiElement> addChild(child: T): T {
        val c = super.addChild(child)
        updateChildren()
        return c
    }

    abstract fun updateChildren()
}