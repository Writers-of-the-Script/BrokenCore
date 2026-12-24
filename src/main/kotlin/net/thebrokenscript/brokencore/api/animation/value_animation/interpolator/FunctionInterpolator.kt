package net.thebrokenscript.brokencore.api.animation.value_animation.interpolator

import net.thebrokenscript.brokencore.api.animation.value_animation.Easing


class FunctionInterpolator<T> : Interpolator<T> {
    private val funcs: Array<out (Float) -> T>
    private val interpolator: IntInterpolator

    constructor(vararg funcs: (Float) -> T) : super(Easing.LINEAR) {
        this.funcs = funcs
        this.interpolator = IntInterpolator()
    }

    constructor(easing: Easing, vararg funcs: (Float) -> T) : super(Easing.LINEAR) {
        this.funcs = funcs
        this.interpolator = IntInterpolator(easing)
    }

    override fun interpolate(delta: Float, min: T, max: T): T {
        val i = interpolator.interpolate(delta, 0, funcs.size - 1)
        return funcs[i](delta)
    }

    override fun withEasing(easing: Easing, delta: Float, min: T, max: T): T {
        val i = interpolator.withEasing(easing, delta, 0, funcs.size - 1)
        return funcs[i](delta)
    }
}
