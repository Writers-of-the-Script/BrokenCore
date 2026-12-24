package net.thebrokenscript.brokencore.api.client.gui.settings

import net.thebrokenscript.brokencore.api.client.gui.button.LabelButton

data class LabelButtonSettings(
    val normalSettings: LabelSettings,
    val hoveredSettings: LabelSettings,
    val pressedSettings: LabelSettings,
    val pressedHoveredSettings: LabelSettings
) {
    fun getSettings(hovered: Boolean, pressed: Boolean) = if (hovered)
        if (pressed) pressedHoveredSettings else hoveredSettings
    else if (pressed)
        pressedSettings else normalSettings

    fun create(text: String, callback: () -> Unit) = LabelButton(
        text,
        this,
        callback
    )

    companion object {
        val DEFAULT = LabelButtonSettings(
            LabelSettings(
                r = 0.8784314f,
                g = 0.8784314f,
                b = 0.8784314f
            ),
            LabelSettings(
                r = 0.0f,
                g = 0.5f,
                b = 1f
            ),
            LabelSettings(
                r = 0.4392157f,
                g = 0.4392157f,
                b = 0.4392157f
            ),
            LabelSettings(
                r = 0.0f,
                g = 0.25f,
                b = 0.5f
            )
        )
    }
}
