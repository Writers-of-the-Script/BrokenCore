package net.thebrokenscript.brokencore.api.animation

import net.thebrokenscript.brokencore.api.animation.value_animation.Easing
import net.thebrokenscript.brokencore.api.animation.value_animation.interpolator.Interpolator
import net.thebrokenscript.brokencore.api.animation.value_animation.interpolator.Vector3fInterpolator
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi


@ExperimentalAnimationApi
class BedrockTransformInterpolator(easing: Easing) : Interpolator<BedrockTransform>(easing) {
    private val interpolator: Vector3fInterpolator = Vector3fInterpolator(easing)

    override fun interpolate(delta: Float, min: BedrockTransform, max: BedrockTransform): BedrockTransform {
        val posA = min.position
        val posB = max.position
        val rotA = min.rotation
        val rotB = max.rotation
        val scaleA = min.scale
        val scaleB = max.scale
        val pivotA = min.pivot
        val pivotB = max.pivot
        val pos = interpolator.interpolate(delta, posA, posB)
        val rot = interpolator.interpolate(delta, rotA, rotB)
        val scale = interpolator.interpolate(delta, scaleA, scaleB)
        val pivot = interpolator.interpolate(delta, pivotA, pivotB)
        return BedrockTransform(pos, rot, scale, pivot)
    }

    override fun withEasing(
        easing: Easing,
        delta: Float,
        min: BedrockTransform,
        max: BedrockTransform
    ): BedrockTransform {
        val posA = min.position
        val posB = max.position
        val rotA = min.rotation
        val rotB = max.rotation
        val scaleA = min.scale
        val scaleB = max.scale
        val pivotA = min.pivot
        val pivotB = max.pivot
        val pos = interpolator.withEasing(easing, delta, posA, posB)
        val rot = interpolator.withEasing(easing, delta, rotA, rotB)
        val scale = interpolator.withEasing(easing, delta, scaleA, scaleB)
        val pivot = interpolator.withEasing(easing, delta, pivotA, pivotB)
        return BedrockTransform(pos, rot, scale, pivot)
    }
}
