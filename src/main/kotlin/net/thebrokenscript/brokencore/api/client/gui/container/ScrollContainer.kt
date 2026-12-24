package net.thebrokenscript.brokencore.api.client.gui.container

import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractContainer
import net.thebrokenscript.brokencore.api.client.gui.impl.GuiElement
import net.thebrokenscript.brokencore.api.client.gui.range.HSlider
import net.thebrokenscript.brokencore.api.client.gui.range.VSlider
import net.thebrokenscript.brokencore.api.client.gui.settings.ScrollContainerSettings

// I have rectified my previous shitty work, if you dare wish to see what I mean, look through commit history of this class
class ScrollContainer(val settings: ScrollContainerSettings) : AbstractContainer(), GuiEventListener {
    private val scrollableContainer = addChildInit(ScrollableContainer())
    private val vScrollbar = addChildInit(VSlider(
            0f..1f, 0f,
            settings.scrollbarBgScalingV,
            settings.scrollbarBgSpriteV,
            settings.grabberScalingV,
            settings.grabberNormalV,
            settings.grabberHoveredV,
            settings.grabberHeldV,
        ) { v, _ -> scrollableContainer.scrollY = v}
    )
    private val hScrollbar = addChildInit(HSlider(
            0f..1f, 0f,
            settings.scrollbarBgScalingH,
            settings.scrollbarBgSpriteH,
            settings.grabberScalingH,
            settings.grabberNormalH,
            settings.grabberHoveredH,
            settings.grabberHeldH,
        ) { v, _ -> scrollableContainer.scrollX = v}
    )
    private var lastW = 0
    private var lastH = 0

    init {
        updateScrollbars(true, true)
    }

    override var w: Int
        get() = super.w
        set(v) {
            val old = w
            super.w = v
            if (old != v) updateScrollbars(true, false)
        }
    override var h: Int
        get() = super.h
        set(v) {
            val old = h
            super.h = v
            if (old != v) updateScrollbars(false, true)
        }

    private fun checkWidth(newWidth: Int, recursionGuard: Boolean = false) {
        val changed = lastW != newWidth
        if (changed) {
            lastW = newWidth
            if (!recursionGuard) checkHeight(h - settings.scrollbarThicknessH, true)
        } else hScrollbar.resetGrabber()
    }
    private fun checkHeight(newHeight: Int, recursionGuard: Boolean = false) {
        val changed = lastH != newHeight
        if (changed) {
            lastH = newHeight
            if (!recursionGuard) checkWidth(w - settings.scrollbarThicknessV, true)
        } else vScrollbar.resetGrabber()
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        vScrollbar.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
    }

    fun updateScrollbars(h: Boolean, v: Boolean) {
        val w = if (scrollableContainer.inVerticalBounds) w else w - settings.scrollbarThicknessH
        scrollableContainer.w = w
        scrollableContainer.h = if (scrollableContainer.inHorizontalBounds) this.h else this.h - settings.scrollbarThicknessV
        if (h) {
            hScrollbar.w = w - settings.scrollbarThicknessV
            hScrollbar.h = settings.scrollbarThicknessH
            hScrollbar.y = this.h - settings.scrollbarThicknessH
            checkWidth(this.w)
        }
        if (v) {
            vScrollbar.h = this.h
            vScrollbar.w = settings.scrollbarThicknessV
            vScrollbar.x = this.w - settings.scrollbarThicknessV
            checkHeight(this.h)
        }
        scrollableContainer.w = w
        scrollableContainer.h = if (scrollableContainer.inHorizontalBounds) this.h else this.h - settings.scrollbarThicknessV
        scrollableContainer.updateChildren()
    }


    override fun <T : GuiElement> addChild(child: T) = scrollableContainer.addChild(child)
    override fun childCount() = scrollableContainer.childCount()
    override fun findChild(cond: (GuiElement) -> Boolean) = scrollableContainer.findChild(cond)

    override fun updateChildren() {
        scrollableContainer.updateChildren()
        updateScrollbars(true, true)
    }
    override fun getRectangle() = super<AbstractContainer>.getRectangle()

    override fun setFocused(focused: Boolean) {}

    override fun isFocused() = false
}