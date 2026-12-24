package net.thebrokenscript.brokencore.api.world

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.ByteArrayTag
import net.minecraft.nbt.Tag
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.ProtoChunk
import net.thebrokenscript.brokencore.api.data.NbtSerializable
import net.thebrokenscript.brokencore.api.dsl.getData
import net.thebrokenscript.brokencore.api.dsl.getDataOrNull
import net.thebrokenscript.brokencore.api.dsl.setData
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import net.thebrokenscript.brokencore.api.world.DepthMap.Data
import net.thebrokenscript.brokencore.impl.registry.BCDataAttachments
import java.nio.ByteBuffer
import kotlin.math.abs

object DepthMap {
    @JvmStatic
    fun set(level: ChunkAccess, pos: BlockPos) = set(level, pos.x, pos.y, pos.z)
    @JvmStatic
    fun set(level: ChunkAccess, x: Int, y: Int, z: Int) {
        var data = level.getDataOrNull(BCDataAttachments.DEPTH_MAP)
        if (data == null) {
            val new = Data()
            level.setData(BCDataAttachments.DEPTH_MAP, new)
            data = new
        }
        data.set(x - level.pos.minBlockX, y, z - level.pos.minBlockZ)
    }

    fun sync() {
    }

    fun get(level: ChunkAccess, x: Int, z: Int): Int {
        var data = level.getDataOrNull(BCDataAttachments.DEPTH_MAP)
        if (data == null) {
            val new = Data()
            level.setData(BCDataAttachments.DEPTH_MAP, new)
            data = new
        }
        return data.get(x - level.pos.minBlockX, z - level.pos.minBlockZ)
    }

    fun update(chunk: ChunkAccess, x: Int, y: Int, z: Int) {
        val curY = chunk.getDataOrNull(BCDataAttachments.DEPTH_MAP)?.get(x, z) ?: chunk.minBuildHeight
        if (y > curY) return
        val x = chunk.pos.getBlockX(x)
        val z = chunk.pos.getBlockZ(z)
        var i = chunk.minSection
        while (i < chunk.maxSection) {
//            if (chunk !is ProtoChunk) {
//                val section = chunk.getSection(chunk.getSectionIndex(i shl 4))
//                if (section.hasOnlyAir()) {
//                    i++
//                    continue
//                }
//            }

            repeat(16) {
                val y = i * 16 + it
                val pos = ChunkPos(x, z).getBlockAt(x, y, z)
                val state = chunk.getBlockState(pos)
                if (!state.isAir) {
                    set(chunk, x, y, z)
                    return
                }
            }
            i++
        }
    }

    @Suppress("ArrayInDataClass")
    @JvmInline
    value class Data(
        @JvmSynthetic internal val heights: ByteArray = ByteArray(512){ Byte.MAX_VALUE }
    ): NbtSerializable {
        private fun Int.shortBytes() =
            ByteBuffer.wrap(ByteArray(2)).putShort(toShort()).array()
        fun set(x: Int, y: Int, z: Int) {
            System.arraycopy(
                y.shortBytes(),
                0,
                heights,
                (z * 16 + x) * 2,
                2
            )
        }

        private fun ByteArray.shortInt(start: Int = 0): Int {
            if (start < 0) {
                val a = 1
            }
            return ByteBuffer.wrap(this).getShort(start).toInt()
        }

        fun get(x: Int, z: Int): Int {
            return heights.shortInt((z * 16 + x) * 2)
        }
        override fun serializeNbt(provider: HolderLookup.Provider) = ByteArrayTag(heights)
        override fun toString(): String {
            var result = ""
            repeat(16) { x ->
                var str = "["
                repeat(16) { z ->
                    val y = get(x, z)
                    if (z < 15) {
                        val v = abs(y)
                        str += "$y,"
                        if (y >= 0) str += " "
                        if (v < 10) str += " "
                        if (v < 100) str += " "
                        if (v < 1000) str += " "
                        if (v < 10000) str += " "
                    }
                    else str += y
                }
                result += "$str]\n"
            }
            return result
        }
        override fun deserializeNbt(provider: HolderLookup.Provider, tag: Tag) {
            (tag as ByteArrayTag).forEachIndexed { index, b ->
                heights[index] = b.asByte
            }
        }
        companion object {
            val converter = ByteArrayConverter(512, Data::heights, ::Data)
        }
    }
}