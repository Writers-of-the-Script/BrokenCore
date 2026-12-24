package net.thebrokenscript.brokencore.api.animation.value_animation.interpolator

import net.thebrokenscript.brokencore.api.animation.value_animation.Easing
import org.joml.Vector2f

class Vector2fInterpolator : Interpolator<Vector2f> {
    constructor(easing: Easing) : super(easing)
    constructor() : super()

    override fun withEasing(easing: Easing, delta: Float, min: Vector2f, max: Vector2f): Vector2f {
        return Vector2f(
            easing.ease(delta, min.x(), max.x(), 1f),
            easing.ease(delta, min.y(), max.y(), 1f)
        )
    }

    override fun interpolate(delta: Float, min: Vector2f, max: Vector2f): Vector2f {
        return Vector2f(
            easing.ease(delta, min.x(), max.x(), 1f),
            easing.ease(delta, min.y(), max.y(), 1f)
        )
    }

    override fun withEasing(
        easing: Easing,
        delta: Float,
        min: Vector2f,
        max: Vector2f,
        prevMin: Vector2f,
        nextMax: Vector2f
    ): Vector2f {
        return Vector2f(
            easing.ease(delta, min.x(), max.x(), 1f, prevMin.x, nextMax.x),
            easing.ease(delta, min.y(), max.y(), 1f, prevMin.y, nextMax.y)
        )
    }

    override fun interpolate(
        delta: Float,
        min: Vector2f,
        max: Vector2f,
        prevMin: Vector2f,
        nextMax: Vector2f
    ): Vector2f {
        return Vector2f(
            easing.ease(delta, min.x(), max.x(), 1f, prevMin.x, nextMax.x),
            easing.ease(delta, min.y(), max.y(), 1f, prevMin.y, nextMax.y)
        )
    }

    companion object {
        val linear: Vector2fInterpolator = Vector2fInterpolator()
    }
}
