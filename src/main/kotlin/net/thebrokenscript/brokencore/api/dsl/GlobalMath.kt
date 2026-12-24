package net.thebrokenscript.brokencore.api.global

import kotlin.Float
import kotlin.math.max
import kotlin.math.min

val Float.toRadians get() = this * (Float.PI / 180f)
val Float.toDegrees get() = this * (180f / Float.PI)
val Double.toRadians get() = this * (Double.PI / 180.0)
val Double.toDegrees get() = this * (180.0 / Double.PI)

val Float.Companion.PI get() = 3.141592f
val Double.Companion.PI get() = 3.14159265359

infix fun Int.min(other: Number): Int = min(this, other.toInt())
infix fun Long.min(other: Number): Long = min(this, other.toLong())
infix fun Float.min(other: Number): Float = min(this, other.toFloat())
infix fun Double.min(other: Number): Double = min(this, other.toDouble())
infix fun Int.max(other: Number): Int = max(this, other.toInt())
infix fun Long.max(other: Number): Long = max(this, other.toLong())
infix fun Float.max(other: Number): Float = max(this, other.toFloat())
infix fun Double.max(other: Number): Double = max(this, other.toDouble())
infix fun Int.clamp(range: IntRange): Int = max(range.first).min(range.last)
infix fun Long.clamp(range: LongRange): Long = max(range.first).min(range.last)
infix fun Float.clamp(range: ClosedFloatingPointRange<Float>): Float = max(range.start).min(range.endInclusive)
infix fun Double.clamp(range: ClosedFloatingPointRange<Double>): Double = max(range.start).min(range.endInclusive)
