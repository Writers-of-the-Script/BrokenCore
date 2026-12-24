package net.thebrokenscript.brokencore.api.client.overlay

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.resource.TexAnimDef
import net.thebrokenscript.brokencore.api.dsl.decodeJsonStringOrThrow

/**
 * With animated overlays, the requested duration will be ignored, and instead the entire animation will play.
 */
class AnimatedOverlayRenderer(id: ResourceLocation, ticks: Long) : OverlayRenderer(id, ticks) {
    private val mc = Minecraft.getInstance()
    private val resources = mc.resourceManager
    private val animDef: TexAnimDef

    init {
        val rawDef = resources.getResourceOrThrow(id.withSuffix(".anim.json"))
        val defText = rawDef.openAsReader().readText()
        val def = TexAnimDef.ENDEC.decodeJsonStringOrThrow(defText)

        animDef = def
    }

    override fun render(graphics: GuiGraphics, w: Int, h: Int) {
        graphics.blit(
            tex,
            0, 0, w, h,
            animDef.frameU(runningTime).toFloat(),
            animDef.frameV(runningTime).toFloat(),
            animDef.frameWidth,
            animDef.frameHeight,
            animDef.textureWidth,
            animDef.textureHeight,
        )
    }

    override val isComplete: Boolean get() = animDef.completed(runningTime)

    fun reset() {
        runningTime = 0
    }

    companion object {
        fun hasAnimationDef(id: ResourceLocation): Boolean =
            Minecraft.getInstance().resourceManager.getResource(id.withSuffix(".anim.json")).isPresent
    }
}