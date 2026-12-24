package net.thebrokenscript.brokencore.api.util

import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.world.phys.Vec3

object ByteUtil {
    fun floatToBytes(f: Float) = intToBytes(f.toBits())
    fun bytesToFloat(bytes: ByteArray) = Float.fromBits(bytesToInt(bytes))
    fun doubleToBytes(d: Double) = longToBytes(d.toBits())
    fun bytesToDouble(bytes: ByteArray) = Double.fromBits(bytesToLong(bytes))

    fun longToBytes(i: Long): ByteArray {
        val array = ByteArray(8)

        for (j in 0 until 8) {
            array[j] = ((i shl (j * 8)) ushr 56).toByte()
        }

        return array
    }

    fun bytesToLong(bytes: ByteArray): Long {
        var aLong: Long = 0

        for (i in bytes.indices) {
            val aByte = bytes[i]

            for (bit in 0..7) {
                aLong = aLong or (((aByte.toLong() and (1L shl bit)) shr bit) shl (((7 - i) * 8) + bit))
            }
        }

        return aLong
    }

    fun intToBytes(i: Int): ByteArray {
        val array = ByteArray(4)

        for (j in 0..3) {
            array[j] = ((i shl (j * 8)) shr 24).toByte()
        }

        return array
    }

    fun bytesToInt(bytes: ByteArray): Int {
        var anInt = 0

        for (i in bytes.indices) {
            val aByte = bytes[i]

            for (bit in 0..7) {
                anInt = anInt or (((aByte.toInt() and (1 shl bit)) shr bit) shl (((3 - i) * 8) + bit))
            }
        }

        return anInt
    }

    fun blockPosToBytes(pos: BlockPos) = vec3iToBytes(pos)
    fun bytesToBlockPos(bytes: ByteArray) = BlockPos(bytesToVec3i(bytes))

    fun bytesToVec3i(bytes: ByteArray): Vec3i {
        val x = ByteArray(4)
        val y = ByteArray(4)
        val z = ByteArray(4)

        System.arraycopy(bytes, 0, x, 0, 4)
        System.arraycopy(bytes, 4, y, 0, 4)
        System.arraycopy(bytes, 8, z, 0, 4)

        return Vec3i(bytesToInt(x), bytesToInt(y), bytesToInt(z))
    }

    fun vec3iToBytes(vec3d: Vec3i): ByteArray {
        val x = doubleToBytes(vec3d.x.toDouble())
        val y = doubleToBytes(vec3d.y.toDouble())
        val z = doubleToBytes(vec3d.z.toDouble())
        val all = ByteArray(12)

        System.arraycopy(x, 0, all, 0, 4)
        System.arraycopy(y, 0, all, 4, 4)
        System.arraycopy(z, 0, all, 8, 4)

        return all
    }

    fun bytesToVec3(bytes: ByteArray): Vec3 {
        val x = ByteArray(8)
        val y = ByteArray(8)
        val z = ByteArray(8)

        System.arraycopy(bytes, 0, x, 0, 8)
        System.arraycopy(bytes, 8, y, 0, 8)
        System.arraycopy(bytes, 16, z, 0, 8)

        return Vec3(bytesToDouble(x), bytesToDouble(y), bytesToDouble(z))
    }

    fun vec3ToBytes(vec3d: Vec3): ByteArray {
        val x = doubleToBytes(vec3d.x)
        val y = doubleToBytes(vec3d.y)
        val z = doubleToBytes(vec3d.z)
        val all = ByteArray(24)

        System.arraycopy(x, 0, all, 0, 8)
        System.arraycopy(y, 0, all, 8, 8)
        System.arraycopy(z, 0, all, 16, 8)

        return all
    }
}
