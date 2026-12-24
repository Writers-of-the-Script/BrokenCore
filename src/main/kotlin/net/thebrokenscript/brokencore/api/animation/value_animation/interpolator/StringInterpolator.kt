package net.thebrokenscript.brokencore.api.animation.value_animation.interpolator

import net.thebrokenscript.brokencore.api.animation.value_animation.Easing


class StringInterpolator : Interpolator<String> {
    private val strings: Array<out String>
    private val interpolator: IntInterpolator

    constructor(easing: Easing, vararg strings: String) : super(Easing.LINEAR) {
        this.strings = strings
        this.interpolator = IntInterpolator(easing)
    }

    constructor(vararg strings: String) : super(Easing.LINEAR) {
        this.strings = strings
        this.interpolator = IntInterpolator()
    }

    override fun withEasing(easing: Easing, delta: Float, min: String, max: String): String {
        val i = interpolator.withEasing(easing, delta, 0, strings.size - 1)
        return strings[i]
    }

    override fun interpolate(delta: Float, min: String, max: String): String {
        val i = interpolator.interpolate(delta, 0, strings.size - 1)
        return strings[i]
    }
}
