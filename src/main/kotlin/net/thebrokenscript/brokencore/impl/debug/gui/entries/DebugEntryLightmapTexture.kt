package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.LightTexture
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.*
import net.thebrokenscript.brokencore.impl.mixin.devtool.LightTextureAccessor


class DebugEntryLightmapTexture : DebugScreenEntry {
    companion object {
        private const val DISPLAY_SIZE = 64
    }

    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()

        if (minecraft.level != null) {
            displayer.addToGroup(DebugGroup.LIGHT, Renderer(minecraft.gameRenderer.lightTexture()))
        }
    }

    override fun isAllowed(reducedDebugInfo: Boolean) = true

    private class Renderer(val textureView: LightTexture) : DebugCustomRenderer {
        override fun render(graphics: GuiGraphics, left: Int, top: Int, side: ScreenSide) {
            val acc = textureView as LightTextureAccessor

            // TODO: Make sure this is actually the correct way to render it lol
            graphics.blit(
                acc.`bc$lightTextureLocation`(),
                left,
                top,
                0.0f,
                0.0f,
                left + 64,
                top + 64,
                16,
                16,
            )
        }

        override fun height(): Int = DISPLAY_SIZE
        override fun width(groupWidth: Int): Int = DISPLAY_SIZE
    }
}