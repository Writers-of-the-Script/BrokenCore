package net.thebrokenscript.brokencore.impl.debug.gui.components

import net.minecraft.client.gui.GuiGraphics

interface DebugCustomRenderer {
    fun render(graphics: GuiGraphics, left: Int, top: Int, side: ScreenSide)
    fun height(): Int
    fun width(groupWidth: Int): Int
}