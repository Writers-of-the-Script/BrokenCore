package net.thebrokenscript.brokencore.api.client.gui.field

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractTextField
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings

class IntField(bgTexture: ResourceLocation, bgScaling: SpriteScalingSettings, previewText: String = "") : AbstractTextField(bgTexture, bgScaling, previewText) {
    var intValue: Int
        get() = text.toIntOrNull() ?: 0
        set(v) {
            text = v.toString()
        }
    var longValue: Long
        get() = text.toLongOrNull() ?: 0
        set(v) {
            text = v.toString()
        }
    init {
        tooltip = "Integer Value"
    }

    override fun isCharacterValid(char: Char, cursorPos: Int): Boolean {
        if (char > 47.toChar() && char < 58.toChar()) return true
        if (char == '-' && !text.contains('-') && cursorPos == 0) return true
        return false
    }
}