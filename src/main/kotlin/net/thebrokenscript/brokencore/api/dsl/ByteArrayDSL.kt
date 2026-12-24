
@file:JvmName("ByteArrayUtil")

package net.thebrokenscript.brokencore.api.dsl

import io.netty.buffer.ByteBuf
import java.nio.ByteBuffer

fun ByteArray.int(byteStartIndex: Int = 0): Int {
    val buf = ByteBuffer.wrap(this)
    buf.position(byteStartIndex)
    return buf.getInt()
}
fun ByteArray.float(byteStartIndex: Int = 0) = Float.fromBits(int(byteStartIndex))


