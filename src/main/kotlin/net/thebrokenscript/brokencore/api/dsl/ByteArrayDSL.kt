
@file:JvmName("ByteArrayUtil")

package net.thebrokenscript.brokencore.api.dsl

import io.netty.buffer.ByteBuf
import java.nio.ByteBuffer

fun ByteArray.short(byteStartIndex: Int = 0): Short {
    val buf = ByteBuffer.wrap(this)
    buf.position(byteStartIndex)
    return buf.getShort()
}

fun ByteArray.byteInt(byteIndex: Int = 0): Int {
    val buf = ByteBuffer.wrap(this)
    return buf.get(byteIndex).toInt()
}

fun ByteArray.shortInt(byteStartIndex: Int = 0): Int {
    val buf = ByteBuffer.wrap(this)
    buf.position(byteStartIndex)
    return buf.getShort().toInt()
}

fun ByteArray.int(byteStartIndex: Int = 0): Int {
    val buf = ByteBuffer.wrap(this)
    buf.position(byteStartIndex)
    return buf.getInt()
}

fun ByteArray.long(byteStartIndex: Int = 0): Long {
    val buf = ByteBuffer.wrap(this)
    buf.position(byteStartIndex)
    return buf.getLong()
}

fun ByteArray.float(byteStartIndex: Int = 0): Float {
    val buf = ByteBuffer.wrap(this)
    buf.position(byteStartIndex)
    return buf.getFloat()
}

fun ByteArray.double(byteStartIndex: Int = 0): Double {
    val buf = ByteBuffer.wrap(this)
    buf.position(byteStartIndex)
    return buf.getDouble()
}




