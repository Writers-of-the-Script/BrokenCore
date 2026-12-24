package net.thebrokenscript.brokencore.impl.debug.gizmos

import net.minecraft.world.phys.Vec3
import kotlin.math.cos
import kotlin.math.sin

@JvmRecord
data class CircleGizmo(val pos: Vec3, val radius: Float, val style: GizmoStyle) : Gizmo {
    companion object {
        private const val CIRCLE_VERTICES: Int = 20
        private const val SEGMENT_SIZE_RADIANS: Float = Math.PI.toFloat() / 10f
    }

    override fun emit(primitives: GizmoPrimitives, alphaMultiplier: Float) {
        if (style.hasStroke() || style.hasFill()) {
            val points = arrayOfNulls<Vec3>(CIRCLE_VERTICES + 1)

            for (i in 0..CIRCLE_VERTICES) {
                val theta = i * SEGMENT_SIZE_RADIANS
                val point = pos.add(radius * cos(theta.toDouble()), 0.0, radius * sin(theta.toDouble()))

                points[i] = point
            }

            points[CIRCLE_VERTICES] = points[0]

            val pointsArr = points.requireNoNulls()

            if (style.hasFill()) {
                val color = style.multipliedFill(alphaMultiplier)

                primitives.addTriangleFan(pointsArr, color)
            }

            if (style.hasStroke()) {
                val color = style.multipliedStroke(alphaMultiplier)

                for (i in 0..CIRCLE_VERTICES) {
                    primitives.addLine(pointsArr[i], pointsArr[i + 1], color, style.strokeWidth)
                }
            }
        }
    }
}

