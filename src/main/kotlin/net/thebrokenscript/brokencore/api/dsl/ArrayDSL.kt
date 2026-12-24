@file:JvmName("ArrayUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.util.RandomSource
import net.thebrokenscript.brokencore.api.util.math.wrap

fun <T> Collection<T>.random(rng: RandomSource) = this.elementAt(rng.nextInt(0, this.size))
fun ByteArray.wGet(index: Int) = this[wrap(index, 0, this.size)]
fun BooleanArray.wGet(index: Int) = this[wrap(index, 0, this.size)]
fun ShortArray.wGet(index: Int) = this[wrap(index, 0, this.size)]
fun IntArray.wGet(index: Int) = this[wrap(index, 0, this.size)]
fun DoubleArray.wGet(index: Int) = this[wrap(index, 0, this.size)]
fun FloatArray.wGet(index: Int) = this[wrap(index, 0, this.size)]
fun LongArray.wGet(index: Int) = this[wrap(index, 0, this.size)]
fun <T> Array<T>.wGet(index: Int) = this[wrap(index, 0, this.size)]
fun ByteArray.reversed(): ByteArray = reversed()
