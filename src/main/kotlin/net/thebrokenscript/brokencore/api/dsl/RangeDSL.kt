@file:JvmName("RangeUtil")

package net.thebrokenscript.brokencore.api.dsl

val IntRange.distance get() = endInclusive - start
val ClosedFloatingPointRange<Float>.distance get() = endInclusive - start
val ClosedFloatingPointRange<Double>.distance get() = endInclusive - start
val LongRange.distance get() = endInclusive - start
