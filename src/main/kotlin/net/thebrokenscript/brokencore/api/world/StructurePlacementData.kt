package net.thebrokenscript.brokencore.api.world

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.saveddata.SavedData
import java.util.concurrent.ConcurrentHashMap

class StructurePlacementData : SavedData() {
    private val timesPlaced = ConcurrentHashMap<String, Int>()
    private val usedChunks = ConcurrentHashMap<Long, String>()

    @Synchronized
    fun canPlace(structId: String, maxCount: Int = 1) = timesPlaced.getOrDefault(structId, 0) < maxCount

    @Synchronized
    fun incrementPlaceCount(structId: String, chunkPos: ChunkPos) {
        timesPlaced[structId] = timesPlaced.getOrDefault(structId, 0) + 1
        usedChunks[chunkPos.toLong()] = structId

        setDirty()
    }

    @Synchronized
    fun getUsedChunks(): Set<Long> = usedChunks.keys

    fun isChunkUsed(chunkPos: ChunkPos): Boolean = usedChunks.containsKey(chunkPos.toLong())

    fun isTooClose(candidate: ChunkPos, minDistanceSqrd: Int): Boolean {
        return usedChunks.keys.any { packed ->
            val pos = ChunkPos(packed)
            val dx = candidate.x - pos.x
            val dz = candidate.z - pos.z
            (dx * dx + dz * dz) < minDistanceSqrd
        }
    }

    override fun save(tag: CompoundTag, registries: HolderLookup.Provider): CompoundTag {
        val tagCount = CompoundTag()

        timesPlaced.forEach { [id, count] -> tagCount.putInt(id, count) }

        tag.put("PlacedCounts", tagCount)

        val tagChunk = ListTag()

        usedChunks.forEach { [packed, id] ->
            val entry = CompoundTag()
            entry.putLong("Pos", packed)
            entry.putString("Id", id)
            tagChunk.add(entry)
        }

        tag.put("UsedChunks", tagChunk)

        return tag
    }

    companion object {
        private const val DATA_NAME = "structure_placements"

        private fun load(tag: CompoundTag, registries: HolderLookup.Provider): StructurePlacementData {
            val data = StructurePlacementData()
            val tagCount = tag.getCompound("PlacedCounts")

            for (key in tagCount.allKeys) {
                data.timesPlaced[key] = tagCount.getInt(key)
            }

            val tagChunk = tag.getList("UsedChunks", 10)

            for (i in tagChunk.indices) {
                val entry = tagChunk.getCompound(i)

                data.usedChunks[entry.getLong("Pos")] = entry.getString("Id")
            }

            return data
        }

        @Suppress("TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
        private val FACTORY = Factory(::StructurePlacementData, ::load, null)

        fun get(level: ServerLevel): StructurePlacementData = level.dataStorage.computeIfAbsent(FACTORY, DATA_NAME)
    }
}