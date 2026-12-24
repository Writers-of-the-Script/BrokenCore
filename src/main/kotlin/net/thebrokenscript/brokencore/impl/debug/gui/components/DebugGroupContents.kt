package net.thebrokenscript.brokencore.impl.debug.gui.components

import com.google.common.base.Strings
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.Rect2i
import net.minecraft.network.chat.Component
import net.thebrokenscript.brokencore.impl.debug.util.ARGB.opaque
import kotlin.math.max


class DebugGroupContents(
    val group: DebugGroup,
    val lines: MutableList<String> = mutableListOf(),
    val facts: MutableList<Pair<String, Component>> = mutableListOf(),
    val customRenderers: MutableList<DebugCustomRenderer> = mutableListOf(),
) {
    companion object {
        private const val MARGIN_RIGHT = 3
        private const val MARGIN_LEFT = 3
        private const val TITLE_LEFT_PADDING = 3
        private const val FACT_NAME_VALUE_PADDING = 5
    }

    fun addFact(name: String, value: Component) = facts.add(name to value)
    fun addCustomRenderer(renderer: DebugCustomRenderer) = customRenderers.add(renderer)

    fun render(graphics: GuiGraphics, top: Int, font: Font, side: ScreenSide, scaledScreenWidth: Int): Rect2i {
        var fullWidth = lines.stream().mapToInt(font::width).max().orElse(0)
        val titleWidth = font.width(group.title ?: "")

        if (titleWidth + TITLE_LEFT_PADDING > fullWidth) {
            fullWidth = titleWidth + TITLE_LEFT_PADDING
        }

        var fullHeight = (lines.size + facts.size) * 9

        if (titleWidth > 0) {
            fullHeight += 9
        }

        val factNameWidth = facts.maxOfOrNull { font.width(it.first) } ?: 0

        for ((_, second) in facts) {
            val width = factNameWidth + 5 + font.width(second)

            if (width > fullWidth) {
                fullWidth = width
            }
        }

        for (customRenderer in customRenderers) {
            fullWidth = max(fullWidth, customRenderer.width(fullWidth))
            fullHeight += customRenderer.height()
        }

        val left = if (side === ScreenSide.LEFT) MARGIN_LEFT else scaledScreenWidth - MARGIN_RIGHT - fullWidth
        var y = top

        if (titleWidth > 0) {
            graphics.fill(left - 1, y - 1, left + fullWidth + 1, y + 9 - 1, -1875890128)
            graphics.drawString(font, group.title, left + MARGIN_LEFT, y, -1, false)
            y += 9
        }

        graphics.fill(left - 1, y - 1, left + fullWidth + 1, top + fullHeight + 1, -1873784752)

        for ((first, second) in facts) {
            val name = "$first:"

            graphics.drawString(
                font, name, left + (factNameWidth - font.width(first)), y, -2039584, false
            )

            graphics.drawString(font, second, left + factNameWidth + FACT_NAME_VALUE_PADDING, y, -3092272, false)

            y += 9
        }

        if (facts.isNotEmpty() && lines.isNotEmpty()) {
            y += 2
        }

        for (line in lines) {
            if (!Strings.isNullOrEmpty(line)) {
                graphics.drawString(font, line, left, y, -2039584, false)
            }

            y += 9
        }

        for (customRenderer in customRenderers) {
            customRenderer.render(graphics, left, y, side)
            y += customRenderer.height()
        }

        if (group.accentColor != null) {
            val accentColor = opaque(group.accentColor)

            if (side === ScreenSide.LEFT) {
                graphics.fill(0, top - 1, 1, top + fullHeight + 1, accentColor)
            } else {
                graphics.fill(scaledScreenWidth - 1, top - 1, scaledScreenWidth, top + fullHeight + 1, accentColor)
            }
        }

        return Rect2i(left, top, fullWidth, fullHeight)
    }
}