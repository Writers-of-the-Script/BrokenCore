package net.thebrokenscript.brokencore.api.client.gui.impl

import net.minecraft.client.gui.navigation.ScreenRectangle

interface RectangleElement: PositionalElement, SizedElement {
    fun setWidth(w: Int) {this.w = w}
    fun setHeight(h: Int) {this.h = h}
    fun getRectangle(): ScreenRectangle = ScreenRectangle(x, y, w, h)
}