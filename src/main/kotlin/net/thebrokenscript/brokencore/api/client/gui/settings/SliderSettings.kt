package net.thebrokenscript.brokencore.api.client.gui.settings

import net.minecraft.resources.ResourceLocation

data class SliderSettings(
    val bgScaling: SpriteScalingSettings,
    val bgSprite: ResourceLocation,
    val grabberScaling: SpriteScalingSettings,
    val grabberNormal: ResourceLocation,
    val grabberHovered: ResourceLocation,
    val grabberHeld: ResourceLocation,
) {
    fun create() {

    }

}