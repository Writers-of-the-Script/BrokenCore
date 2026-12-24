package net.thebrokenscript.brokencore.api.client.gui.misc

import net.minecraft.client.gui.components.events.GuiEventListener
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.impl.GuiDraggable
import org.joml.Vector2i

class DragBox(
    private val dragCallback: DragBox.(localClickPos: Vector2i, localPos: Vector2i) -> Unit = { clickPos, pos ->
        dragElement(clickPos, pos)
    }
) : AbstractGuiNode2D(), GuiDraggable, GuiEventListener {
    override var dragging = false
    override var hovered = false
    override var clickX = 0
    override var clickY = 0

    override fun mouseEntered(mouseX: Int, mouseY: Int) {
        hovered = true
    }

    override fun mouseExited(mouseX: Int, mouseY: Int) {
        hovered = false
    }

    override fun canDrag(mouseX: Number, mouseY: Number) = isMouseOver(mouseX, mouseY)
    override fun getRectangle() = super<AbstractGuiNode2D>.getRectangle()
    override fun mouseDragged(mouseX: Double, mouseY: Double, button: Int, dragX: Double, dragY: Double) = false

    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        if (dragging)
            dragCallback(Vector2i(clickX, clickY), Vector2i(mouseX.toInt(), mouseY.toInt()))
        else
            if (canDrag(mouseX, mouseY) && !hovered)
                mouseEntered(mouseX.toInt(), mouseY.toInt())
            else if (hovered)
                mouseExited(mouseX.toInt(), mouseY.toInt())
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        val canDrag = canDrag(mouseX, mouseY) && button == 0

        if (canDrag) {
            clickX = mouseX.localX()
            clickY = mouseY.localY()
        }
        dragging = canDrag
        return canDrag
    }
    fun dragElement(clickPos: Vector2i, mousePos: Vector2i) {
        val parent = parent
        if (parent !is AbstractGuiNode2D) return
        val clickPos = clickPos.globalize()
        val nodeX = parent.globalX
        val nodeY = parent.globalY
        val mouseX = nodeX - mousePos.x
        val mouseY = nodeY - mousePos.y
        val dragX = clickPos.x - nodeX
        val dragY = clickPos.y - nodeY
        parent.x = mouseX + dragX
        parent.y = mouseY + dragY
    }
    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        dragging = false
        return false
    }
    override fun isFocused() = false
    override fun setFocused(focused: Boolean) {}
}