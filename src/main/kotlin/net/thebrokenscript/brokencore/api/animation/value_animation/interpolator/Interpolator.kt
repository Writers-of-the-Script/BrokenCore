package net.thebrokenscript.brokencore.api.animation.value_animation.interpolator

import net.thebrokenscript.brokencore.api.animation.value_animation.Easing


abstract class Interpolator<T> {
    @JvmField
    val easing: Easing

    constructor(easing: Easing) {
        this.easing = easing
    }

    constructor() {
        this.easing = Easing.LINEAR
    }

    abstract fun interpolate(delta: Float, min: T, max: T): T

    abstract fun withEasing(easing: Easing, delta: Float, min: T, max: T): T

    open fun interpolate(delta: Float, min: T, max: T, prevMin: T, nextMax: T): T = interpolate(delta, min, max)

    open fun withEasing(easing: Easing, delta: Float, min: T, max: T, prevMin: T, nextMax: T): T =
        withEasing(easing, delta, min, max)
}
