package net.thebrokenscript.brokencore.api.xcsf

import net.minecraft.commands.arguments.blocks.BlockStateParser
import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.block.Block

class PackedBlock(val localX: Int, val localY: Int, val localZ: Int, val stateDef: String)

class XcsfStructure(
    val size: Vec3i, val data: Map<String, List<BlockPos>>
) {
    val sectionCache: Map<ChunkPos, Map<Int, List<PackedBlock>>> by lazy {
        val map = mutableMapOf<ChunkPos, MutableMap<Int, MutableList<PackedBlock>>>()

        for ((stateDef, targets) in data) {
            for (pos in targets) {
                val chunkPos = ChunkPos(pos.x shr 4, pos.z shr 4)
                val sectionIdx = pos.y shr 4

                val chunkMap = map.computeIfAbsent(chunkPos) { mutableMapOf() }
                val sectionList = chunkMap.computeIfAbsent(sectionIdx) { mutableListOf() }

                sectionList.add(PackedBlock(pos.x and 15, pos.y and 15, pos.z and 15, stateDef))
            }
        }
        map
    }

    fun place(level: ServerLevel, pos: BlockPos) {
        val chunks = hashSetOf<ChunkPos>()

        for ((stateDef, targets) in data) {
            val lookup = level.holderLookup(Registries.BLOCK)
            val stateResult = BlockStateParser.parseForBlock(lookup, stateDef, true)
            val state = stateResult.blockState

            for (target in targets) {
                val real = pos.offset(target)

                if (chunks.add(ChunkPos(real))) {
                    level.getChunkAt(real)
                }

                level.setBlock(real, state, Block.UPDATE_NONE, 0)
            }
        }

        for (chunk in chunks) {
            val real = level.getChunk(chunk.x, chunk.z)

            level.server.execute {
                level.lightEngine.propagateLightSources(chunk)

                for (player in level.chunkSource.chunkMap.getPlayers(chunk, false)) {
                    player.connection.chunkSender.markChunkPendingToSend(real)
                }
            }
        }
    }
}
