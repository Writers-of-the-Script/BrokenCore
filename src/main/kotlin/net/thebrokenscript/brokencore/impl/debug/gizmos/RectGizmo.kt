package net.thebrokenscript.brokencore.impl.debug.gizmos

import net.minecraft.core.Direction
import net.minecraft.world.phys.Vec3

@JvmRecord
data class RectGizmo(val a: Vec3, val b: Vec3, val c: Vec3, val d: Vec3, val style: GizmoStyle) : Gizmo {
    companion object {
        fun fromCuboidFace(cuboidCornerA: Vec3, cuboidCornerB: Vec3, face: Direction, style: GizmoStyle) = when (face) {
            Direction.DOWN -> RectGizmo(
                Vec3(cuboidCornerA.x, cuboidCornerA.y, cuboidCornerA.z),
                Vec3(cuboidCornerB.x, cuboidCornerA.y, cuboidCornerA.z),
                Vec3(cuboidCornerB.x, cuboidCornerA.y, cuboidCornerB.z),
                Vec3(cuboidCornerA.x, cuboidCornerA.y, cuboidCornerB.z),
                style
            )

            Direction.UP -> RectGizmo(
                Vec3(cuboidCornerA.x, cuboidCornerB.y, cuboidCornerA.z),
                Vec3(cuboidCornerA.x, cuboidCornerB.y, cuboidCornerB.z),
                Vec3(cuboidCornerB.x, cuboidCornerB.y, cuboidCornerB.z),
                Vec3(cuboidCornerB.x, cuboidCornerB.y, cuboidCornerA.z),
                style
            )

            Direction.NORTH -> RectGizmo(
                Vec3(cuboidCornerA.x, cuboidCornerA.y, cuboidCornerA.z),
                Vec3(cuboidCornerA.x, cuboidCornerB.y, cuboidCornerA.z),
                Vec3(cuboidCornerB.x, cuboidCornerB.y, cuboidCornerA.z),
                Vec3(cuboidCornerB.x, cuboidCornerA.y, cuboidCornerA.z),
                style
            )

            Direction.SOUTH -> RectGizmo(
                Vec3(cuboidCornerA.x, cuboidCornerA.y, cuboidCornerB.z),
                Vec3(cuboidCornerB.x, cuboidCornerA.y, cuboidCornerB.z),
                Vec3(cuboidCornerB.x, cuboidCornerB.y, cuboidCornerB.z),
                Vec3(cuboidCornerA.x, cuboidCornerB.y, cuboidCornerB.z),
                style
            )

            Direction.WEST -> RectGizmo(
                Vec3(cuboidCornerA.x, cuboidCornerA.y, cuboidCornerA.z),
                Vec3(cuboidCornerA.x, cuboidCornerA.y, cuboidCornerB.z),
                Vec3(cuboidCornerA.x, cuboidCornerB.y, cuboidCornerB.z),
                Vec3(cuboidCornerA.x, cuboidCornerB.y, cuboidCornerA.z),
                style
            )

            Direction.EAST -> RectGizmo(
                Vec3(cuboidCornerB.x, cuboidCornerA.y, cuboidCornerA.z),
                Vec3(cuboidCornerB.x, cuboidCornerB.y, cuboidCornerA.z),
                Vec3(cuboidCornerB.x, cuboidCornerB.y, cuboidCornerB.z),
                Vec3(cuboidCornerB.x, cuboidCornerA.y, cuboidCornerB.z),
                style
            )
        }
    }

    override fun emit(primitives: GizmoPrimitives, alphaMultiplier: Float) {
        if (style.hasFill()) {
            val color = style.multipliedFill(alphaMultiplier)

            primitives.addQuad(a, b, c, d, color)
        }

        if (style.hasStroke()) {
            val color = style.multipliedStroke(alphaMultiplier)

            primitives.addLine(a, b, color, style.strokeWidth)
            primitives.addLine(b, c, color, style.strokeWidth)
            primitives.addLine(c, d, color, style.strokeWidth)
            primitives.addLine(d, a, color, style.strokeWidth)
        }
    }
}
