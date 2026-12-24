package net.thebrokenscript.brokencore.api.animation

import net.minecraft.client.model.geom.PartPose
import net.thebrokenscript.brokencore.api.animation.value_animation.Easing
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi
import org.joml.Vector3f

@ExperimentalAnimationApi
data class BedrockTransform(
    val position: Vector3f,
    val scale: Vector3f,
    val rotation: Vector3f,
    val pivot: Vector3f
) {


    fun toModelTransform(): PartPose {
        return PartPose.offsetAndRotation(
            position.x,
            position.y,
            position.z,
            Math.toRadians(rotation.x.toDouble()).toFloat(),
            Math.toRadians(rotation.y.toDouble()).toFloat(),
            Math.toRadians(rotation.z.toDouble()).toFloat()
        )
    }



    override fun toString(): String {
        return "BedrockTransform{" +
                "position=" + position +
                ", scale=" + scale +
                ", rotation=" + rotation +
                ", pivot=" + pivot +
                '}'
    }

    fun copy(): BedrockTransform {
        return BedrockTransform(Vector3f(position), Vector3f(scale), Vector3f(rotation), Vector3f(pivot))
    }

    fun interpolate(delta: Float, other: BedrockTransform): BedrockTransform {
        return interpolator.interpolate(delta, this, other)
    }

    companion object {
        private val interpolator = BedrockTransformInterpolator(Easing.LINEAR)
        val ZERO get() = BedrockTransform(Vector3f(0f), Vector3f(1f), Vector3f(0f), Vector3f(0f))

    }
}
