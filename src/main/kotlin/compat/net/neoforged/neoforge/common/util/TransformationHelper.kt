/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.common.util

import com.mojang.math.Transformation
import net.minecraft.util.Mth
import net.minecraft.util.StringRepresentable
import org.joml.Quaternionf
import org.joml.Quaternionfc
import org.joml.Vector3f
import org.joml.Vector4f
import kotlin.math.acos

object TransformationHelper {
    fun quatFromXYZ(xyz: Vector3f, degrees: Boolean) = quatFromXYZ(xyz.x, xyz.y, xyz.z, degrees)
    fun quatFromXYZ(xyz: FloatArray, degrees: Boolean) = quatFromXYZ(xyz[0], xyz[1], xyz[2], degrees)

    fun quatFromXYZ(x: Float, y: Float, z: Float, degrees: Boolean): Quaternionf {
        val conversionFactor = if (degrees) Math.PI.toFloat() / 180 else 1f

        return Quaternionf().rotationXYZ(x * conversionFactor, y * conversionFactor, z * conversionFactor)
    }

    fun makeQuaternion(values: FloatArray) = Quaternionf(values[0], values[1], values[2], values[3])
    fun lerp(from: Vector3f, to: Vector3f, progress: Float) = Vector3f(from).also { it.lerp(to, progress) }

    private const val THRESHOLD = 0.9995

    fun slerp(v0: Quaternionfc, v1: Quaternionfc, t: Float): Quaternionf {
        // From https://en.wikipedia.org/w/index.php?title=Slerp&oldid=928959428
        // License: CC BY-SA 3.0 https://creativecommons.org/licenses/by-sa/3.0/

        // Compute the cosine of the angle between the two vectors.
        // If the dot product is negative, slerp won't take
        // the shorter path. Note that v1 and -v1 are equivalent when
        // the negation is applied to all four components. Fix by
        // reversing one quaternion.

        var v1 = v1
        var dot = v0.x() * v1.x() + v0.y() * v1.y() + v0.z() * v1.z() + v0.w() * v1.w()

        if (dot < 0.0f) {
            v1 = Quaternionf(-v1.x(), -v1.y(), -v1.z(), -v1.w())
            dot = -dot
        }

        // If the inputs are too close for comfort, linearly interpolate
        // and normalize the result.
        if (dot > THRESHOLD) {
            val x = Mth.lerp(t, v0.x(), v1.x())
            val y = Mth.lerp(t, v0.y(), v1.y())
            val z = Mth.lerp(t, v0.z(), v1.z())
            val w = Mth.lerp(t, v0.w(), v1.w())

            return Quaternionf(x, y, z, w)
        }

        // Since dot is in range [0, DOT_THRESHOLD], acos is safe
        val angle01 = acos(dot.toDouble()).toFloat()
        val angle0t = angle01 * t
        val sin0t = Mth.sin(angle0t)
        val sin01 = Mth.sin(angle01)
        val sin1t = Mth.sin(angle01 - angle0t)

        val s1 = sin0t / sin01
        val s0 = sin1t / sin01

        return Quaternionf(
            s0 * v0.x() + s1 * v1.x(), s0 * v0.y() + s1 * v1.y(), s0 * v0.z() + s1 * v1.z(), s0 * v0.w() + s1 * v1.w()
        )
    }

    fun slerp(one: Transformation, that: Transformation, progress: Float) = Transformation(
        lerp(one.translation, that.translation, progress),
        slerp(one.leftRotation, that.leftRotation, progress),
        lerp(one.scale, that.scale, progress),
        slerp(one.rightRotation, that.rightRotation, progress)
    )

    fun epsilonEquals(v1: Vector4f, v2: Vector4f, epsilon: Float): Boolean {
        return Mth.abs(v1.x() - v2.x()) < epsilon && Mth.abs(v1.y() - v2.y()) < epsilon && Mth.abs(v1.z() - v2.z()) < epsilon && Mth.abs(
            v1.w() - v2.w()
        ) < epsilon
    }

    enum class TransformOrigin(val vector: Vector3f, private val transformName: String) : StringRepresentable {
        CENTER(Vector3f(.5f, .5f, .5f), "center"), CORNER(Vector3f(), "corner"), OPPOSING_CORNER(
            Vector3f(1f, 1f, 1f), "opposing-corner"
        );

        override fun getSerializedName(): String = transformName

        companion object {
            fun fromString(originName: String): TransformOrigin? {
                if (CENTER.serializedName == originName) return CENTER
                if (CORNER.serializedName == originName) return CORNER
                if (OPPOSING_CORNER.serializedName == originName) return OPPOSING_CORNER

                return null
            }
        }
    }
}
