package net.thebrokenscript.brokencore.api.client.gui.settings

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Style
import net.minecraft.util.FastColor
import net.minecraft.util.FormattedCharSequence
import net.thebrokenscript.brokencore.api.client.gui.label.FormattedLabel
import net.thebrokenscript.brokencore.api.client.gui.label.Label
import net.thebrokenscript.brokencore.api.dsl.MC

data class LabelSettings(
    val dropShadow: Boolean = false,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underlined: Boolean = false,
    val strikethrough: Boolean = false,
    val obfuscated: Boolean = false,
    val background: Boolean = false,
    val r: Float = 1f,
    val g: Float = 1f,
    val b: Float = 1f,
    val a: Float = 1f,
    val bgR: Float = 0f,
    val bgG: Float = 0f,
    val bgB: Float = 0f,
    val bgA: Float = 0f,
) {

    fun create(text: String) = Label(text, this)
    fun create(text: String,  formatter: (index: Int, char: Char) -> String) = FormattedLabel(text, this, formatter)

    val style: Style = Style.EMPTY
        .withBold(bold)
        .withItalic(italic)
        .withUnderlined(underlined)
        .withStrikethrough(strikethrough)
        .withObfuscated(obfuscated)
        .withColor(FastColor.ARGB32.colorFromFloat(a, r, g, b))
    fun getTextWidth(text: String) = MC.font.width(FormattedCharSequence.forward(text, style))

    /**
     * @return Rendered text width
     */
    fun render(guiGraphics: GuiGraphics, text: String, x: Int, y: Int, w: Int, h: Int, zIndex: Int): Int {
        guiGraphics.pose().pushPose()
        guiGraphics.pose().translate(0f,0f, zIndex.toFloat())
        guiGraphics.enableScissor(x, y, x + w, y + h)
        val width = guiGraphics.drawString(MC.font, text, x, y, FastColor.ARGB32.colorFromFloat(a, r, g, b), dropShadow)
        if (background)
            guiGraphics.fill(x - 2, y - 2, x + width + 2, y + 11, FastColor.ARGB32.colorFromFloat(bgA, bgR, bgG, bgB));
        guiGraphics.disableScissor()
        guiGraphics.pose().popPose()
        return width
    }

    companion object {
        val DEFAULT = LabelSettings()
    }

}