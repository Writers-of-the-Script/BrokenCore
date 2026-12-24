package net.thebrokenscript.brokencore.api.client.gui.abstr

import net.minecraft.client.gui.components.events.GuiEventListener
import net.thebrokenscript.brokencore.api.client.gui.impl.Hoverable

abstract class AbstractButton(protected var callback: () -> Unit) : AbstractGuiNode2D(), Hoverable, GuiEventListener {
    open var pressed = false; protected set
    open var toggleMode = false
    override var hovered = false
    open fun canPress(mouseX: Int, mouseY: Int) = isMouseOver(mouseX, mouseY)

    override fun getRectangle() = super<AbstractGuiNode2D>.getRectangle()
    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        if (!active) {
            hovered = false
            pressed = false
            return
        }
        val mouseOver = isMouseOver(mouseX.toInt(), mouseY.toInt())
        if (mouseOver && !hovered)
            mouseEntered(mouseX.toInt(), mouseY.toInt())
        else if (hovered && !mouseOver)
            mouseExited(mouseX.toInt(), mouseY.toInt())
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (hovered && active) {
            if (button == 0) {
                pressed = if (toggleMode) !pressed else true
                if (pressed) callback()
            }

        }
        return false
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (!toggleMode && button == 0) pressed = false
        return false
    }

    override fun isFocused() = false
    override fun setFocused(focused: Boolean) {}
}