package net.thebrokenscript.brokencore.impl.debug.util

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap
import net.minecraft.Util
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.level.chunk.status.ChunkStatus
import net.thebrokenscript.brokencore.impl.debug.data.ChunkLoadStatusView
import net.thebrokenscript.brokencore.impl.debug.util.ARGB.opaque

object LevelLoadingState {
    private val COLORS = Util.make(Object2IntOpenHashMap<ChunkStatus>()) { map ->
        map.defaultReturnValue(0)

        map.put(ChunkStatus.EMPTY, 5526612)
        map.put(ChunkStatus.STRUCTURE_STARTS, 10066329)
        map.put(ChunkStatus.STRUCTURE_REFERENCES, 6250897)
        map.put(ChunkStatus.BIOMES, 2254370)
        map.put(ChunkStatus.NOISE, 8434258)
        map.put(ChunkStatus.SURFACE, 3159410)
        map.put(ChunkStatus.CARVERS, 3159410)
        map.put(ChunkStatus.FEATURES, 2213376)
        map.put(ChunkStatus.INITIALIZE_LIGHT, 13421772)
        map.put(ChunkStatus.LIGHT, 16769184)
        map.put(ChunkStatus.SPAWN, 15884384)
        map.put(ChunkStatus.FULL, 16777215)
    }

    fun extractChunksForRendering(
        graphics: GuiGraphics,
        xCenter: Int,
        yCenter: Int,
        size: Int,
        margin: Int,
        statusView: ChunkLoadStatusView,
        showCenter: Boolean
    ) {
        val width = size + margin
        val diameter = statusView.radius() * 2 + 1
        val totalWidth = diameter * width - margin
        val xStart = xCenter - totalWidth / 2
        val yStart = yCenter - totalWidth / 2

        if (showCenter) {
            val centerWidth = width / 2 + 1

            graphics.fill(
                xCenter - centerWidth,
                yCenter - centerWidth,
                xCenter + centerWidth,
                yCenter + centerWidth,
                -65536,
            )
        }

        for (x in 0..<diameter) {
            for (z in 0..<diameter) {
                val status = statusView.get(x, z)
                val xCellStart = xStart + x * width
                val yCellStart = yStart + z * width

                graphics.fill(
                    xCellStart,
                    yCellStart,
                    xCellStart + size,
                    yCellStart + size,
                    opaque(COLORS.getInt(status)),
                )
            }
        }
    }
}