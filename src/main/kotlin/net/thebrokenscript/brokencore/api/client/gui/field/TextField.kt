package net.thebrokenscript.brokencore.api.client.gui.field

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractTextField
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings

class TextField(bgTexture: ResourceLocation, bgScaling: SpriteScalingSettings, previewText: String = "") : AbstractTextField(bgTexture, bgScaling, previewText) {
    override fun isCharacterValid(char: Char, cursorPos: Int) = true
}