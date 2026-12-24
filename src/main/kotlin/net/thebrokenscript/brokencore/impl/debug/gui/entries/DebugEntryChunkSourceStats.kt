package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import net.thebrokenscript.brokencore.impl.mixin.devtool.ClientLevelAccessor
import net.thebrokenscript.brokencore.impl.mixin.devtool.ServerLevelAccessor


class DebugEntryChunkSourceStats : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()

        if (minecraft.level != null) {
            displayer.addFactToGroup(DebugGroup.PERFORMANCE_IMPACTORS, "Client Chunks") { fact ->
                fact
                    .value(minecraft.level!!.chunkSource.loadedChunksCount)
                    .text(" loaded (")
                    .value(minecraft.level!!.chunkSource.gatherStats().split(",")[0])
                    .text(" max)")
            }

            val entityStorage = (minecraft.level as ClientLevelAccessor).`bc$entityStorage`()

            val stats = entityStorage.gatherStats()
            val sect = stats.split(",")[1]
            val ticking = stats.split(",")[2]

            displayer.addFactToGroup(DebugGroup.PERFORMANCE_IMPACTORS, "Client Entities") { fact ->
                fact
                    .value(entityStorage.count())
                    .text(" in ")
                    .value(sect)
                    .text(" sections (")
                    .value(ticking)
                    .text(" ticking chunks)")
            }
        }

        if (serverOrClientLevel is ServerLevel) {
            displayer.addFactToGroup(DebugGroup.PERFORMANCE_IMPACTORS, "Server Chunks") { fact ->
                fact.value(serverOrClientLevel.chunkSource.loadedChunksCount).value(" loaded")
            }

            displayer.addFactToGroup(DebugGroup.PERFORMANCE_IMPACTORS, "Server Entities") { fact ->
                fact.value((serverOrClientLevel as ServerLevelAccessor).`bc$entityManager`().gatherStats())
            }
        }
    }

    override fun isAllowed(reducedDebugInfo: Boolean): Boolean {
        return true
    }
}