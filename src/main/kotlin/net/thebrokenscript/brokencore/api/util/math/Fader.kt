package net.thebrokenscript.brokencore.api.util.math

import net.minecraft.util.Mth
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.ulp


interface Fader<T: Number> {
    val fadeTime: T
    val fadeLength: T
    val fadeMin: T
    val fadeMax: T
    fun fade(time: T): T
}
class FloatFader(
    override val fadeTime: Float,
    override val fadeLength: Float,
    override val fadeMin: Float,
    override val fadeMax: Float,
): Fader<Float> {
    private val half = fadeLength * 0.5f
    private val deltaMul = 1 / fadeTime

    override fun fade(time: Float): Float {
        val t = max(if (time >= half) abs(time - fadeLength) else time, 0f.ulp)
        val r = Mth.clamp(Mth.lerp(t / fadeTime, fadeMin, fadeMax), fadeMin, fadeMax)
        val a = t
        return r
    }
}

