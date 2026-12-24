package net.thebrokenscript.brokencore.api.client.gui.button

import net.minecraft.client.gui.GuiGraphics
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractButton
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteButtonSettings

open class SpriteButton (
    val spriteSettings: SpriteButtonSettings,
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
        spriteSettings.spriteScalingSettings.render(guiGraphics, spriteSettings.getSprite(hovered, pressed), this)
    }
}