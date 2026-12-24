package net.thebrokenscript.brokencore.impl.debug.gui.components

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.Rect2i

class DebugColumn(private val side: ScreenSide) {
    private var currentGroups = mutableListOf<DebugGroup>()

    var previousGroups = mutableListOf<DebugGroup>()
        private set

    var heightSoFar: Int = 0
        private set

    fun clear() {
        previousGroups = mutableListOf()
        currentGroups = mutableListOf()
    }

    fun newFrame() {
        previousGroups = currentGroups
        currentGroups = mutableListOf()
        heightSoFar = MARGIN_TOP
    }

    fun containsGroup(group: DebugGroup): Boolean = previousGroups.contains(group) || currentGroups.contains(group)
    fun isFull(maxHeight: Int): Boolean = heightSoFar >= maxHeight

    fun add(contents: DebugGroupContents, graphics: GuiGraphics, font: Font, scaledScreenWidth: Int) {
        val rect: Rect2i = contents.render(graphics, heightSoFar, font, side, scaledScreenWidth)

        heightSoFar += rect.height + 9
        currentGroups.add(contents.group)
    }

    companion object {
        private const val MARGIN_TOP = 2
    }
}
