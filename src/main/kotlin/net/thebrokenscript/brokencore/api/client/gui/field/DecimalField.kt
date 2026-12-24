package net.thebrokenscript.brokencore.api.client.gui.field

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractTextField
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings

class DecimalField(bgTexture: ResourceLocation, bgScaling: SpriteScalingSettings, previewText: String = "") : AbstractTextField(bgTexture, bgScaling, previewText) {
    var floatValue: Float
        get() = text.toFloatOrNull() ?: 0f
        set(v) {
            text = v.toString()
        }
    var doubleValue: Double
        get() = text.toDoubleOrNull() ?: 0.0
        set(v) {
            text = v.toString()
        }
    var intValue: Int
        get() = text.toIntOrNull() ?: 0
        set(v) {
            text = v.toString()
        }
    var longValue: Long
        get() = text.toLongOrNull() ?: 0L
        set(v) {
            text = v.toString()
        }
    init {
        tooltip = "Decimal Value"
    }

    override fun isCharacterValid(char: Char, cursorPos: Int): Boolean {
        if (char > 47.toChar() && char < 58.toChar()) return true
        if (char == '-' && !text.contains('-') && cursorPos == 0) return true
        if (char == '.' && !text.contains('.') && text.contains(Regex("[0-9]"))) return true
        return false
    }
}