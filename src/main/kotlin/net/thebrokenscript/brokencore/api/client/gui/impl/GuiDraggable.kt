package net.thebrokenscript.brokencore.api.client.gui.impl

import org.joml.Vector2i

interface GuiDraggable: Hoverable {
    var dragging: Boolean
    var clickX: Int
    var clickY: Int

    fun canDrag(mouseX: Number, mouseY: Number) = false


}