package net.thebrokenscript.brokencore.api.client.gui.button

import net.minecraft.client.gui.GuiGraphics
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractButton
import net.thebrokenscript.brokencore.api.client.gui.settings.TextPanelButtonSettings
import net.thebrokenscript.brokencore.api.dsl.MC

class TextPanelButton(
    var text: String,
    val settings: TextPanelButtonSettings,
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
        val spriteScalingSettings = settings.spriteButtonSettings.spriteScalingSettings
        super.render(guiGraphics, mouseX, mouseY, partialTick, globalX, globalY)
        spriteScalingSettings.render(guiGraphics, settings.getSprite(hovered, pressed), this)
        val settings =  settings.getSettings(hovered, pressed)
        settings.render(guiGraphics, text,
            globalX + (w / 2) - (MC.font.width(text) / 2),
            globalY + (h / 2) - (spriteScalingSettings.h * 2),
            w,
            h,
            zIndex
        )
    }

}