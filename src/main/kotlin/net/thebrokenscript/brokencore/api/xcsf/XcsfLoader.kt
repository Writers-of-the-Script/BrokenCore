package net.thebrokenscript.brokencore.api.xcsf

import io.netty.buffer.ByteBuf
import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import java.nio.charset.Charset

/**
 * XCSF: eXtra Compressed Structure Format
 */
object XcsfLoader {
    @JvmStatic
    fun decode(buf: ByteBuf): XcsfStructure {
        val sizeX = buf.readUnsignedIntLE()
        val sizeY = buf.readUnsignedIntLE()
        val sizeZ = buf.readUnsignedIntLE()

        val idLen = buf.readUnsignedByte()
        val paletteLen = buf.readUnsignedByte()

        val modIds = mutableListOf<String>()
        val palette = mutableListOf<String>()

        repeat((0 until idLen).count()) {
            val len = buf.readUnsignedByte()
            val str = buf.readCharSequence(len.toInt(), Charset.defaultCharset()).toString()

            modIds.add(str)
        }

        repeat((0 until paletteLen).count()) {
            val idPos = buf.readUnsignedByte()
            val len = buf.readUnsignedByte()
            val str = buf.readCharSequence(len.toInt(), Charset.defaultCharset()).toString()
            val id = "${modIds[idPos.toInt()]}:$str"

            palette.add(id)
        }

        val finalWorld = mutableMapOf<String, List<BlockPos>>()

        for (idx in 0 until paletteLen) {
            val key = palette[idx]
            val positions = mutableListOf<BlockPos>()
            val len = buf.readUnsignedIntLE()

            repeat((0 until len).count()) {
                val flag = buf.readUnsignedByte() == 1.toShort()

                if (flag) {
                    val start = buf.readUnsignedIntLE()
                    val len = buf.readUnsignedIntLE()

                    for (it in start..start + len) {
                        positions.add(unpackPos(it))
                    }
                } else {
                    positions.add(unpackPos(buf.readUnsignedIntLE()))
                }
            }

            finalWorld[key] = positions
        }

        return XcsfStructure(Vec3i(sizeX.toInt(), sizeY.toInt(), sizeZ.toInt()), finalWorld)
    }

    const val MASK: Long = 0b111111111

    private fun unpackPos(value: Long): BlockPos {
        val x = (value shr 18) and MASK
        val y = (value shr 9) and MASK
        val z = value and MASK

        return BlockPos(x.toInt(), y.toInt(), z.toInt())
    }
}
