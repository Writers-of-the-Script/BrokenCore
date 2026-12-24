package net.thebrokenscript.brokencore.api.client.gui.button

import net.minecraft.client.gui.GuiGraphics
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractButton
import net.thebrokenscript.brokencore.api.client.gui.settings.LabelButtonSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.LabelSettings
import kotlin.math.max

class LabelButton(
    val text: String,
    val settings: LabelButtonSettings,
    callback: () -> Unit
) : AbstractButton(callback) {

    override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int
    ) {
        settings.getSettings(hovered, pressed).render(guiGraphics, text, globalX, globalY, w, h, zIndex)
    }
}