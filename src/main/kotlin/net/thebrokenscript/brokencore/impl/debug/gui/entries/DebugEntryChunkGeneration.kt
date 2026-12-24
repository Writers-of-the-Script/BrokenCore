package net.thebrokenscript.brokencore.impl.debug.gui.entries

import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugGroup
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenDisplayer
import net.thebrokenscript.brokencore.impl.debug.gui.components.DebugScreenEntry
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.BiomeSourceDebugExt
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ChunkGeneratorDebugExt


class DebugEntryChunkGeneration : DebugScreenEntry {
    override fun display(
        displayer: DebugScreenDisplayer, serverOrClientLevel: Level?, clientChunk: LevelChunk?, serverChunk: LevelChunk?
    ) {
        val minecraft = Minecraft.getInstance()
        val entity = minecraft.getCameraEntity()
        val serverLevel = serverOrClientLevel as? ServerLevel

        if (entity != null && serverLevel != null) {
            val feetPos = entity.blockPosition()

            update(serverChunk, feetPos, serverLevel, displayer)
        }
    }

    private fun update(
        serverChunk: LevelChunk?, feetPos: BlockPos, serverLevel: ServerLevel, displayer: DebugScreenDisplayer
    ) {
        val chunkSource = serverLevel.chunkSource
        val generator = chunkSource.generator
        val randomState = chunkSource.randomState()

        val addFact: (String, String) -> Unit = { key, value ->
            displayer.addFactToGroup(DebugGroup.CHUNK_GENERATION, key) { fact -> fact.value(value) }
        }

        if (generator is ChunkGeneratorDebugExt) {
            generator.`bc$addBetterDebugScreenInfo`(addFact, randomState, feetPos)
        }

        val sampler = randomState.sampler()
        val biomeSource = generator.getBiomeSource()

        if (biomeSource is BiomeSourceDebugExt) {
            biomeSource.`bc$addBetterDebugInfo`(addFact, feetPos, sampler)
        }

        if (serverChunk != null && serverChunk.isOldNoiseGeneration) {
            addFact("Blending", "Old")
        }
    }
}