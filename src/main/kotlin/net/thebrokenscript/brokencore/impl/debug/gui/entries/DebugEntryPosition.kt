package net.thebrokenscript.brokencore.impl.debug.gui.entries

import it.unimi.dsi.fastutil.longs.LongSets
import net.minecraft.client.Minecraft
import net.minecraft.core.Direction
import net.minecraft.core.SectionPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry


class DebugEntryPosition : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val entity = minecraft.getCameraEntity()

        if (entity != null) {
            val feetPos = entity.blockPosition()
            val chunkPos = ChunkPos(feetPos)
            val direction = entity.direction

            val faceString = when (direction) {
                Direction.NORTH -> "Towards negative Z"
                Direction.SOUTH -> "Towards positive Z"
                Direction.WEST -> "Towards negative X"
                Direction.EAST -> "Towards positive X"
                else -> "Invalid"
            }

            val chunks =
                if (serverOrClientLevel is ServerLevel) serverOrClientLevel.forcedChunks else LongSets.EMPTY_SET

            displayer.addFactToGroup(DebugGroup.POSITION, "XYZ") { fact ->
                fact
                    .formattedValue("%.3f", minecraft.getCameraEntity()!!.x)
                    .text(" / ")
                    .formattedValue("%.5f", minecraft.getCameraEntity()!!.y)
                    .text(" / ")
                    .formattedValue("%.3f", minecraft.getCameraEntity()!!.z)
            }

            displayer.addFactToGroup(DebugGroup.POSITION, "Block") { fact ->
                fact.value(feetPos.x).text(" ").value(feetPos.y).text(" ").value(feetPos.z)
            }

            displayer.addFactToGroup(DebugGroup.POSITION, "Chunk") { fact ->
                fact
                    .value(chunkPos.x)
                    .text(" ")
                    .value(SectionPos.blockToSectionCoord(feetPos.y))
                    .text(" ")
                    .value(chunkPos.z)
                    .text(" [")
                    .value(chunkPos.regionLocalX)
                    .text(" ")
                    .value(chunkPos.regionLocalZ)
                    .text(" in ")
                    .formattedValue("r.%d.%d.mca", chunkPos.regionX, chunkPos.regionZ)
                    .text("]")
            }

            displayer.addFactToGroup(DebugGroup.POSITION, "Facing") { fact ->
                fact
                    .value(direction.toString())
                    .text(" (")
                    .value(faceString)
                    .text(") (")
                    .formattedValue("%.1f", Mth.wrapDegrees(entity.yRot))
                    .text(" / ")
                    .formattedValue("%.1f", Mth.wrapDegrees(entity.xRot))
                    .text(")")
            }

            displayer.addFactToGroup(DebugGroup.POSITION, "Dimension") { fact ->
                fact.value(minecraft.level!!.dimension().location().toString())
            }

            if (!chunks.isEmpty()) {
                displayer.addFactToGroup(DebugGroup.POSITION, "Forced Chunks") { fact -> fact.value(chunks.size) }
            }
        }
    }
}