package net.thebrokenscript.brokencore.api.client.gui.settings

import net.thebrokenscript.brokencore.api.client.gui.button.TextPanelButton

data class TextPanelButtonSettings(
    val spriteButtonSettings: SpriteButtonSettings,
    val labelButtonSettings: LabelButtonSettings
) {

    fun getSettings(hovered: Boolean, pressed: Boolean) = labelButtonSettings.getSettings(hovered, pressed)
    fun getSprite(hovered: Boolean, pressed: Boolean) = spriteButtonSettings.getSprite(hovered, pressed)

    fun create(text: String, callback: () -> Unit) = TextPanelButton(
        text,
        this,
        callback
    )

}
