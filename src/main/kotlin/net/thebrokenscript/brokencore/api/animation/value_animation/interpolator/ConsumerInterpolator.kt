package net.thebrokenscript.brokencore.api.animation.value_animation.interpolator

import net.thebrokenscript.brokencore.api.animation.value_animation.Easing


class ConsumerInterpolator : Interpolator<Int> {
    private val funcs: Array<out (Float) -> Unit>
    private val interpolator: IntInterpolator

    constructor(easing: Easing, vararg funcs: (Float) -> Unit) : super(Easing.LINEAR) {
        this.funcs = funcs
        this.interpolator = IntInterpolator(easing)
    }

    constructor(vararg funcs: (Float) -> Unit) : super(Easing.LINEAR) {
        this.funcs = funcs
        this.interpolator = IntInterpolator()
    }

    override fun withEasing(easing: Easing, delta: Float, min: Int, max: Int): Int {
        val i = interpolator.withEasing(easing, delta, 0, funcs.size - 1)
        funcs[i](delta)
        return 0
    }

    override fun interpolate(delta: Float, min: Int, max: Int): Int {
        val i = interpolator.interpolate(delta, 0, funcs.size - 1)
        funcs[i](delta)
        return 0
    }
}
