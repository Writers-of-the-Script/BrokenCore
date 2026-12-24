package net.thebrokenscript.brokencore.api.world

import net.minecraft.core.registries.Registries
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.chunk.LevelChunkSection
import net.minecraft.world.level.levelgen.Heightmap
import net.thebrokenscript.brokencore.impl.config.BCConfigs
import net.thebrokenscript.brokencore.impl.mixin.features.chunkremover.ChunkAccessAccessor

/**
 * My crazy fast chunk remover.
 */
object ChunkHelper {
    /**
     * Clear a specific chunk.
     * This will only work on the server-side.
     *
     * This works by clearing the heightmaps and chunk sections.
     * It's much more efficient than setting each block in the chunk, one at a time.
     */
    fun clearChunk(level: LevelAccessor, x: Double, z: Double) {
        if (BCConfigs.server.disableChunkRemoval) return

        if (level !is ServerLevel) return

        val chunkX = x.toInt() shr 4
        val chunkZ = z.toInt() shr 4
        val chunk = level.getChunk(chunkX, chunkZ)

        chunk.clearAllBlockEntities()
        chunk.unregisterTickContainerFromLevel(level)

        val map = (chunk as ChunkAccessAccessor).brokencore_getHeightmaps()
        val keys = map.keys

        for (key in keys) {
            map[key] = Heightmap(chunk, key)
        }

        chunk.sections.fill(null)

        val biomes = level.registryAccess().registryOrThrow(Registries.BIOME)

        for (i in chunk.sections.indices) {
            if (chunk.sections[i] != null) continue

            chunk.sections[i] = LevelChunkSection(biomes)
        }

        chunk.isLightCorrect = false
        chunk.registerTickContainerInLevel(level)
        chunk.isUnsaved = true

        level.players().forEach {
            it.connection.send(ClientboundLevelChunkWithLightPacket(chunk, level.lightEngine, null, null))
        }
    }
}