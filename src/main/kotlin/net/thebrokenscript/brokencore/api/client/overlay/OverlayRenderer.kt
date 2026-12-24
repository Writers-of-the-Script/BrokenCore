package net.thebrokenscript.brokencore.api.client.overlay

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation

open class OverlayRenderer(protected val tex: ResourceLocation, protected val ticks: Long) {
    protected var runningTime: Int = 0

    open fun tick() {
        runningTime++
    }

    open fun render(graphics: GuiGraphics, w: Int, h: Int) {
        graphics.blit(
            tex, 0, 0, 0f, 0f, w, h, w, h
        )
    }

    open val isComplete get() = runningTime >= ticks
}
