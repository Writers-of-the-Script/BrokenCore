package net.thebrokenscript.brokencore.api.client.gui.abstr

import net.minecraft.client.gui.GuiGraphics
import net.thebrokenscript.brokencore.api.client.gui.settings.LabelSettings
import kotlin.math.max

abstract class AbstractLabel(text: String = "", val settings: LabelSettings = LabelSettings()) : AbstractGuiNode2D() {
    var textWidth: Int = 0; private set
    open var text: String = text
        set(v) {
            field = v
            updateTextWidth()
        }
    init {
        updateTextWidth()
    }


    var clipText: Boolean = false
    override var w: Int = 16
        get() = if (clipText) super.w
        else max(super.w, textWidth)

    final override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int
    ) {
        textWidth = settings.render(guiGraphics, text, globalX, globalY, w, h, zIndex)
        render(guiGraphics, mouseX, mouseY, partialTick, globalX, globalY, textWidth)
    }
    open fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int,
        textWidth: Int
    ) {}
    fun updateTextWidth() {
        textWidth = settings.getTextWidth(text)
    }
}