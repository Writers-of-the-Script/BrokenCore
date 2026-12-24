package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.server.level.ChunkLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.data.ChunkLoadStatusView
import net.thebrokenscript.brokencore.impl.debug.gui.components.*
import net.thebrokenscript.brokencore.impl.debug.util.LevelLoadingState
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.MinecraftServerDebugExt


class DebugEntryChunkLoadStatus : DebugScreenEntry {
    companion object {
        private const val CHUNK_SECTION_SIZE_PX = 3
        private const val CHUNK_SECTION_MARGIN_PX = 2
    }

    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val singleplayerServer = minecraft.singleplayerServer

        if (singleplayerServer != null && minecraft.player != null) {
            val statusView =
                (singleplayerServer as MinecraftServerDebugExt).`bc$createChunkLoadStatusView`(16 + ChunkLevel.RADIUS_AROUND_FULL_CHUNK)

            statusView.moveTo(minecraft.player!!.level().dimension(), minecraft.player!!.chunkPosition())
            displayer.addToGroup(DebugGroup.CHUNK_GENERATION, Renderer(statusView))
        }
    }

    @JvmRecord
    private data class Renderer(val statusView: ChunkLoadStatusView) : DebugCustomRenderer {
        override fun render(graphics: GuiGraphics, left: Int, top: Int, side: ScreenSide) {
            val size = height()

            LevelLoadingState.extractChunksForRendering(
                graphics,
                left + size / 2,
                top + size / 2,
                CHUNK_SECTION_SIZE_PX,
                CHUNK_SECTION_MARGIN_PX,
                statusView,
                true,
            )
        }

        override fun height(): Int {
            val diameter: Int = statusView.radius() * CHUNK_SECTION_MARGIN_PX + 1
            val width = 5

            return diameter * width - 1
        }

        override fun width(groupWidth: Int) = height()
    }
}
