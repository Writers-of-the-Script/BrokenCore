@file:JvmName("RandomUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.util.Mth
import net.minecraft.util.RandomSource

fun <T> RandomSource.choose(from: Array<T>) = from[nextInt(0, from.size)]
fun <T> RandomSource.choose(from: List<T>) = from[nextInt(0, from.size)]

fun RandomSource.nextFloat(min: Float, max: Float) = Mth.nextFloat(this, min, max)
fun RandomSource.nextDouble(min: Double, max: Double) = Mth.nextDouble(this, min, max)
