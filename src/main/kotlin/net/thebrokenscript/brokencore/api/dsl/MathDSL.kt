@file:JvmName("MathUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.thebrokenscript.brokencore.api.event.GameEvent

val Int.squared get() = this * this
val Float.squared get() = this * this
val Double.squared get() = this * this

infix fun Number.ishr(other: Int) = toInt() shr other
infix fun Number.ishl(other: Int) = toInt() shl other

operator fun IntRange.contains(other: IntRange) = first in other || last in other
operator fun IntRange.contains(other: LongRange) = first in other || last in other
operator fun LongRange.contains(other: IntRange) = first in other || last in other
operator fun LongRange.contains(other: LongRange) = first in other || last in other

fun Int.fractionOf(fraction: Number) = (toDouble() * fraction.toDouble()).toInt()

@Suppress("NOTHING_TO_INLINE") inline fun Float.raw() = toRawBits()
@Suppress("NOTHING_TO_INLINE") inline fun Double.raw() = toRawBits()

val Float.bytes: ByteArray
    get() {
        val int = this.toRawBits()
        return byteArrayOf(
            ((int shr 24) and 0xFF).toByte(),
            ((int shr 16) and 0xFF).toByte(),
            ((int shr 8) and 0xFF).toByte(),
            (int and 0xFF).toByte(),
        )
    }
fun Int.bytes() = byteArrayOf(
    (this ushr 24).toByte(),
    ((this ushr 16) and 0xff).toByte(),
    ((this ushr 8) and 0xff).toByte(),
    (this and 0xff).toByte(),
)