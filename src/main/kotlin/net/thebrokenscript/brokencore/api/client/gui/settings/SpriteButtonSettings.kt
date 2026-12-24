package net.thebrokenscript.brokencore.api.client.gui.settings

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.button.SpriteButton

data class SpriteButtonSettings(
    val spriteScalingSettings: SpriteScalingSettings,
    val normalSprite: ResourceLocation,
    val normalHoveredSprite: ResourceLocation = normalSprite,
    val pressedSprite: ResourceLocation = normalSprite,
    val pressedHoveredSprite: ResourceLocation = normalSprite,
) {
    fun getSprite(hovered: Boolean, pressed: Boolean) = if (hovered)
        if (pressed) pressedHoveredSprite else normalHoveredSprite
    else if (pressed)
        pressedSprite else normalSprite
    operator fun invoke(callback: () -> Unit) = SpriteButton(this, callback)
}
