package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import net.thebrokenscript.brokencore.impl.debug.util.debugName


class DebugEntrySpawnCounts : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val entity = minecraft.getCameraEntity()
        val serverLevel = serverOrClientLevel as? ServerLevel

        if (entity != null && serverLevel != null) {
            val chunkSource = serverLevel.chunkSource
            val lastSpawnState = chunkSource.lastSpawnState

            if (lastSpawnState != null) {
                val mobCategoryCounts = lastSpawnState.mobCategoryCounts
                val chunkCount = lastSpawnState.spawnableChunkCount

                displayer.addFactToGroup(DebugGroup.SPAWN_COUNTS, "Chunks") { fact -> fact.value(chunkCount) }

                for (category in MobCategory.entries) {
                    displayer.addFactToGroup(DebugGroup.SPAWN_COUNTS, category.debugName) { fact ->
                        fact.value(mobCategoryCounts.getInt(category))
                    }
                }
            }
        }
    }
}