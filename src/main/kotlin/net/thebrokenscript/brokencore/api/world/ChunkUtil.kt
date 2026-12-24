package net.thebrokenscript.brokencore.api.world

import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket
import net.minecraft.resources.ResourceKey
import net.minecraft.server.TickTask
import net.minecraft.server.level.ServerChunkCache
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.level.TicketType
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.chunk.LevelChunkSection
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.impl.config.BCConfigs
import net.thebrokenscript.brokencore.impl.mixin.features.chunkremover.ChunkAccessAccessor

/**
 * Utilities for manipulating chunks.
 */
object ChunkUtil {
    /**
     * Move a chunk up by a set number of blocks. offsetY has to be power of 16. i.e. (int * 16)
     */
    fun moveChunkUp(level: ServerLevel, blockX: Int, blockZ: Int, offsetY: Int) {
        if (BCConfigs.server.disableChunkRemoval) return
        require(offsetY % 16 == 0)

        val chunkX = blockX shr 4
        val chunkZ = blockZ shr 4
        val chunk = level.getChunk(chunkX, chunkZ) as LevelChunk

        val sectionOffset = offsetY shr 4

        val oldBlockEntities = chunk.blockEntities
            .mapKeys { it.key.immutable() }

        chunk.clearAllBlockEntities()

        val biomes = level.registryAccess().registryOrThrow(Registries.BIOME)
        val newSections = arrayOfNulls<LevelChunkSection>(chunk.sections.size)

        for (i in chunk.sections.indices) {
            val old = chunk.sections[i] ?: continue
            val newIndex = i + sectionOffset

            if (newIndex in newSections.indices) {
                newSections[newIndex] = old
            }
        }

        for (i in newSections.indices) {
            if (newSections[i] == null) {
                newSections[i] = LevelChunkSection(biomes)
            }
        }

        for (i in chunk.sections.indices) {
            chunk.sections[i] = newSections[i]
        }

        for (section in chunk.sections) {
            section?.recalcBlockCounts()
        }

        for ((oldPos, oldBe) in oldBlockEntities) {
            val newPos = oldPos.offset(0, offsetY, 0)

            if (newPos.y !in level.minBuildHeight until level.maxBuildHeight) continue

            val state = chunk.getBlockState(newPos)
            if (!state.hasBlockEntity()) continue

            val block = state.block
            if (block !is EntityBlock) continue

            val newBe = block.newBlockEntity(newPos, state) ?: continue
            val tag = oldBe.saveWithFullMetadata(level.registryAccess())

            tag.putInt("x", newPos.x)
            tag.putInt("y", newPos.y)
            tag.putInt("z", newPos.z)

            newBe.loadWithComponents(tag, level.registryAccess())

            chunk.setBlockEntity(newBe)
            level.setBlockEntity(newBe)
        }

        recalcHeightmaps(chunk)

        chunk.isLightCorrect = false

        val baseX = chunk.pos.x shl 4
        val baseZ = chunk.pos.z shl 4

        for (x in 0..15) {
            for (z in 0..15) {
                for (y in level.minBuildHeight until level.maxBuildHeight step 16) {
                    level.lightEngine.checkBlock(BlockPos(baseX + x, y, baseZ + z))
                }
            }
        }

        chunk.isUnsaved = true

        val chunkPosObj = chunk.pos
        val chunkCache = level.chunkSource as ServerChunkCache
        val distanceManager = chunkCache.chunkMap.distanceManager

        distanceManager.removeTicket(TicketType.PLAYER, chunkPosObj, 0, chunkPosObj)

        //TODO: this is temporary reflection (shouldn't cause issues cuz IP is hardly ever updated and no need for real compatibility yet)
        // once we want to use features of IP we should remove this and make real compatibility layer(?), also this is probably awful
        level.server.tell(TickTask(level.server.tickCount + 2) {
            try {
                val trackingClass = Class.forName("qouteall.imm_ptl.core.chunk_loading.ImmPtlChunkTracking")
                val playerChunkLoadingClass = Class.forName("qouteall.imm_ptl.core.chunk_loading.PlayerChunkLoading")
                val watchRecordClass = Class.forName("qouteall.imm_ptl.core.chunk_loading.ImmPtlChunkTracking\$PlayerWatchRecord")

                val getWatchRecord = trackingClass.getMethod("getWatchRecordForChunk",
                    ResourceKey::class.java, Int::class.java, Int::class.java)
                val getPlayerInfo = trackingClass.getMethod("getPlayerInfo", ServerPlayer::class.java)
                val markPendingLoading = playerChunkLoadingClass.getMethod("markPendingLoading", watchRecordClass)
                val doChunkSending = playerChunkLoadingClass.getMethod("doChunkSending", ServerPlayer::class.java)

                @Suppress("UNCHECKED_CAST")
                val records = getWatchRecord.invoke(null, level.dimension(), chunkPosObj.x, chunkPosObj.z)
                    as? Map<ServerPlayer, Any>

                records?.forEach { (player, record) ->
                    record.javaClass.getDeclaredField("isLoadedToPlayer").also {
                        it.isAccessible = true
                        it.set(record, false)
                    }
                    val playerInfo = getPlayerInfo.invoke(null, player)
                    markPendingLoading.invoke(playerInfo, record)
                    doChunkSending.invoke(playerInfo, player)
                }
            } catch (_: Exception) {}
            level.players().forEach { player ->
                if (player.chunkTrackingView.isInViewDistance(chunkPosObj.x, chunkPosObj.z)) {
                    player.connection.send(
                        ClientboundLevelChunkWithLightPacket(
                            chunk,
                            level.lightEngine,
                            null,
                            null
                        )
                    )
                }
            }
        })

        val ticking = level.gameRules.getInt(GameRules.RULE_RANDOMTICKING)
        level.tickChunk(chunk, ticking)

        // Move entities in the chunk
        val chunkBounds = AABB(
            baseX.toDouble(),
            level.minBuildHeight.toDouble(),
            baseZ.toDouble(),
            (baseX + 16).toDouble(),
            level.maxBuildHeight.toDouble(),
            (baseZ + 16).toDouble()
        )

        val entities = level.getEntities(null as Entity?, chunkBounds)
        for (entity in entities) {
            val newY = entity.y + offsetY
            if (newY >= level.minBuildHeight && newY < level.maxBuildHeight) {
                entity.teleportTo(entity.x, newY, entity.z)
            }
        }

        for (x in 0..15) {
            for (z in 0..15) {
                for (y in level.minBuildHeight until level.maxBuildHeight) {
                    val pos = BlockPos(baseX + x, y, baseZ + z)
                    val state = chunk.getBlockState(pos)

                    if (!state.isAir) {
                        state.tick(level, pos, level.random)
                        level.updateNeighborsAt(pos, state.block)
                        level.updateNeighbourForOutputSignal(pos, state.block)
                    }
                }
            }
        }
    }

    private fun recalcHeightmaps(chunk: LevelChunk) {
        val heightmaps = (chunk as ChunkAccessAccessor).brokencore_getHeightmaps()

        for (type in heightmaps.keys) {
            heightmaps[type] = Heightmap(chunk, type)
        }
    }
}