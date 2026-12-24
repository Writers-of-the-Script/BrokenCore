package net.thebrokenscript.brokencore.api.animation.value_animation.interpolator

import net.thebrokenscript.brokencore.api.animation.value_animation.Easing
import org.joml.Vector3f

class Vector3fInterpolator : Interpolator<Vector3f> {
    constructor(easing: Easing) : super(easing)

    constructor() : super()

    override fun withEasing(easing: Easing, delta: Float, min: Vector3f, max: Vector3f): Vector3f {
        return Vector3f(
            easing.ease(delta, min.x(), max.x(), 1f),
            easing.ease(delta, min.y(), max.y(), 1f),
            easing.ease(delta, min.z(), max.z(), 1f)
        )
    }

    override fun interpolate(delta: Float, min: Vector3f, max: Vector3f): Vector3f {
        return Vector3f(
            easing.ease(delta, min.x(), max.x(), 1f),
            easing.ease(delta, min.y(), max.y(), 1f),
            easing.ease(delta, min.z(), max.z(), 1f)
        )
    }

    override fun withEasing(
        easing: Easing,
        delta: Float,
        min: Vector3f,
        max: Vector3f,
        prevMin: Vector3f,
        nextMax: Vector3f
    ): Vector3f {
        return Vector3f(
            easing.ease(delta, min.x(), max.x(), 1f, prevMin.x, nextMax.x),
            easing.ease(delta, min.y(), max.y(), 1f, prevMin.y, nextMax.y),
            easing.ease(delta, min.z(), max.z(), 1f, prevMin.z, nextMax.z)
        )
    }

    override fun interpolate(
        delta: Float,
        min: Vector3f,
        max: Vector3f,
        prevMin: Vector3f,
        nextMax: Vector3f
    ): Vector3f {
        return Vector3f(
            easing.ease(delta, min.x(), max.x(), 1f, prevMin.x, nextMax.x),
            easing.ease(delta, min.y(), max.y(), 1f, prevMin.y, nextMax.y),
            easing.ease(delta, min.z(), max.z(), 1f, prevMin.z, nextMax.z)
        )
    }

    companion object {
        val linear: Vector3fInterpolator = Vector3fInterpolator()
    }
}
