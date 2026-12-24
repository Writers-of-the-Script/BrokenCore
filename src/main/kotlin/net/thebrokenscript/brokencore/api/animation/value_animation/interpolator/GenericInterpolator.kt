package net.thebrokenscript.brokencore.api.animation.value_animation.interpolator

import net.thebrokenscript.brokencore.api.animation.value_animation.Easing


class GenericInterpolator<T> : Interpolator<T> {
    private val objs: Array<out T>
    private val interpolator: IntInterpolator

    constructor(easing: Easing, vararg objs: T) : super(Easing.LINEAR) {
        this.objs = objs
        this.interpolator = IntInterpolator(easing)
    }

    constructor(vararg objs: T) : super(Easing.LINEAR) {
        this.objs = objs
        this.interpolator = IntInterpolator()
    }

    override fun withEasing(easing: Easing, delta: Float, min: T, max: T): T {
        val i = interpolator.withEasing(easing, delta, 0, objs.size - 1)
        return objs[i]
    }

    override fun interpolate(delta: Float, min: T, max: T): T {
        val i = interpolator.interpolate(delta, 0, objs.size - 1)
        return objs[i]
    }
}
