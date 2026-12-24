package net.thebrokenscript.brokencore.api.client.gui.settings

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.container.ScrollContainer

data class ScrollContainerSettings(
    val scrollbarBgScalingH: SpriteScalingSettings,
    val scrollbarBgSpriteH: ResourceLocation,
    val grabberScalingH: SpriteScalingSettings,
    val grabberNormalH: ResourceLocation,
    val grabberHoveredH: ResourceLocation,
    val grabberHeldH: ResourceLocation,
    val scrollbarBgScalingV: SpriteScalingSettings,
    val scrollbarBgSpriteV: ResourceLocation,
    val grabberScalingV: SpriteScalingSettings,
    val grabberNormalV: ResourceLocation,
    val grabberHoveredV: ResourceLocation,
    val grabberHeldV: ResourceLocation,
    val scrollbarThicknessH: Int,
    val scrollbarThicknessV: Int
) {
    constructor(
        h: SliderSettings,
        v: SliderSettings,
        scrollbarThicknessH: Int,
        scrollbarThicknessV: Int
    ) : this(
        h.bgScaling,
        h.bgSprite,
        h.grabberScaling,
        h.grabberNormal,
        h.grabberHovered,
        h.grabberHeld,
        v.bgScaling,
        v.bgSprite,
        v.grabberScaling,
        v.grabberNormal,
        v.grabberHovered,
        v.grabberHeld,
        scrollbarThicknessH,
        scrollbarThicknessV

    )

    fun create() = ScrollContainer(this)

}