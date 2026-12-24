package net.thebrokenscript.brokencore.impl.client

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.DeltaTracker
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.LayeredDraw
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.overlay.AnimatedOverlayRenderer
import net.thebrokenscript.brokencore.api.client.overlay.OverlayRenderer
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.compat.vivecraft.VRInterface

@SideOnly(Side.CLIENT)
object OverlayLayer : LayeredDraw.Layer {
    private val activeOverlays: MutableList<OverlayRenderer> = mutableListOf()

    @Synchronized
    @JvmStatic
    fun activateOverlay(texture: ResourceLocation, ticks: Long) {
        activeOverlays += if (AnimatedOverlayRenderer.hasAnimationDef(texture)) {
            AnimatedOverlayRenderer(texture, ticks)
        } else {
            OverlayRenderer(texture, ticks)
        }
    }

    @Synchronized
    @JvmStatic
    fun forceActivateAnimatedOverlay(overlay: AnimatedOverlayRenderer) {
        activeOverlays += overlay
    }

    fun getActiveOverlays(): MutableList<OverlayRenderer> = activeOverlays

    @JvmStatic
    fun clearOverlays() {
        activeOverlays.clear()
    }

    fun tick() {
        for (overlay in activeOverlays) {
            overlay.tick()
        }
    }

    override fun render(g: GuiGraphics, deltaTracker: DeltaTracker) {
        if (VRInterface.instance?.isVrEnabled() == true) return

        actuallyRender(g)
    }

    fun actuallyRender(g: GuiGraphics) {
        RenderSystem.enableBlend()

        val w = g.guiWidth()
        val h = g.guiHeight()

        val removalQueue = mutableListOf<OverlayRenderer>()

        for (overlay in activeOverlays) {
            if (overlay.isComplete) removalQueue.add(overlay)

            overlay.render(g, w, h)
        }

        activeOverlays.removeAll(removalQueue)
        RenderSystem.disableBlend()
    }
}