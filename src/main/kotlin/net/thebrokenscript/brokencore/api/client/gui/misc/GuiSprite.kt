package net.thebrokenscript.brokencore.api.client.gui.misc

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings

@Suppress("unused")
class GuiSprite(
    var sprite: ResourceLocation,
    val scaling: SpriteScalingSettings = SpriteScalingSettings.STRETCH
) : AbstractGuiNode2D() {
    override fun render(
        guiGraphics: GuiGraphics,
        mouseX: Int,
        mouseY: Int,
        partialTick: Float,
        globalX: Int,
        globalY: Int
    ) {
        scaling.render(
            guiGraphics,
            sprite,
            this
        )
    }
}