package net.thebrokenscript.brokencore.api.animation.value_animation.interpolator

import net.thebrokenscript.brokencore.api.animation.value_animation.Easing
import kotlin.math.floor


class IntInterpolator : Interpolator<Int> {
    constructor(easing: Easing) : super(easing)

    constructor() : super()

    override fun withEasing(easing: Easing, delta: Float, min: Int, max: Int): Int {
        return (floor(easing.ease(delta, min.toFloat(), max.toFloat(), 1.0f).toDouble())).toInt()
    }

    override fun interpolate(delta: Float, min: Int, max: Int): Int {
        return (floor(easing.ease(delta, min.toFloat(), max.toFloat(), 1.0f).toDouble())).toInt()
    }

    override fun withEasing(easing: Easing, delta: Float, min: Int, max: Int, prevMin: Int, nextMax: Int): Int {
        return (floor(
            easing
                .ease(delta, min.toFloat(), max.toFloat(), 1.0f, prevMin.toFloat(), nextMax.toFloat())
                .toDouble()
        )).toInt()
    }

    override fun interpolate(delta: Float, min: Int, max: Int, prevMin: Int, nextMax: Int): Int {
        return (floor(
            easing
                .ease(delta, min.toFloat(), max.toFloat(), 1.0f, prevMin.toFloat(), nextMax.toFloat())
                .toDouble()
        )).toInt()
    }

    companion object {
        val linear: IntInterpolator = IntInterpolator()
    }
}
