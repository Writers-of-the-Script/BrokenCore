package net.thebrokenscript.brokencore.api.animation.value_animation.interpolator

import net.thebrokenscript.brokencore.api.animation.value_animation.Easing
import kotlin.math.max
import kotlin.math.min


class FloatInterpolator : Interpolator<Float> {
    constructor(easing: Easing) : super(easing)

    constructor() : super()

    override fun withEasing(easing: Easing, delta: Float, min: Float, max: Float): Float {
        return easing.ease(if (min < max) delta else 1.0f - delta, min(max, min), max(max, min), 1.0f)
    }

    override fun interpolate(delta: Float, min: Float, max: Float): Float {
        return easing.ease(if (min < max) delta else 1.0f - delta, min(max, min), max(max, min), 1.0f)
    }

    override fun withEasing(
        easing: Easing,
        delta: Float,
        min: Float,
        max: Float,
        prevMin: Float,
        nextMax: Float
    ): Float {
        return easing.ease(if (min < max) delta else 1.0f - delta, min(max, min), max(max, min), 1.0f, prevMin, nextMax)
    }

    override fun interpolate(delta: Float, min: Float, max: Float, prevMin: Float, nextMax: Float): Float {
        return easing.ease(
            if (min < max) delta else 1.0f - delta,
            min(max, min),
            max(max, min),
            1.0f,
            prevMin,
            nextMax
        )
    }

    companion object {
        val linear: FloatInterpolator = FloatInterpolator()
        val sine_out: FloatInterpolator = FloatInterpolator(Easing.SINE_OUT)
        val sine_in: FloatInterpolator = FloatInterpolator(Easing.SINE_IN)
        val sine_in_out: FloatInterpolator = FloatInterpolator(Easing.SINE_IN_OUT)
    }
}
