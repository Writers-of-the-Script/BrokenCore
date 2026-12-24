package net.thebrokenscript.brokencore.impl.debug.gizmos

import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.util.ARGB


class CuboidGizmo(val aabb: AABB, val style: GizmoStyle, val coloredCornerStroke: Boolean) : Gizmo {
    override fun emit(primitives: GizmoPrimitives, alphaMultiplier: Float) {
        val x0 = this.aabb.minX
        val y0 = this.aabb.minY
        val z0 = this.aabb.minZ
        val x1 = this.aabb.maxX
        val y1 = this.aabb.maxY
        val z1 = this.aabb.maxZ

        if (this.style.hasFill()) {
            val color = this.style.multipliedFill(alphaMultiplier)

            primitives.addQuad(Vec3(x1, y0, z0), Vec3(x1, y1, z0), Vec3(x1, y1, z1), Vec3(x1, y0, z1), color)
            primitives.addQuad(Vec3(x0, y0, z0), Vec3(x0, y0, z1), Vec3(x0, y1, z1), Vec3(x0, y1, z0), color)
            primitives.addQuad(Vec3(x0, y0, z0), Vec3(x0, y1, z0), Vec3(x1, y1, z0), Vec3(x1, y0, z0), color)
            primitives.addQuad(Vec3(x0, y0, z1), Vec3(x1, y0, z1), Vec3(x1, y1, z1), Vec3(x0, y1, z1), color)
            primitives.addQuad(Vec3(x0, y1, z0), Vec3(x0, y1, z1), Vec3(x1, y1, z1), Vec3(x1, y1, z0), color)
            primitives.addQuad(Vec3(x0, y0, z0), Vec3(x1, y0, z0), Vec3(x1, y0, z1), Vec3(x0, y0, z1), color)
        }

        if (this.style.hasStroke()) {
            val color = this.style.multipliedStroke(alphaMultiplier)

            primitives.addLine(
                Vec3(x0, y0, z0),
                Vec3(x1, y0, z0),
                if (this.coloredCornerStroke) ARGB.multiply(color, -34953) else color,
                this.style.strokeWidth
            )

            primitives.addLine(
                Vec3(x0, y0, z0),
                Vec3(x0, y1, z0),
                if (this.coloredCornerStroke) ARGB.multiply(color, -8913033) else color,
                this.style.strokeWidth
            )

            primitives.addLine(
                Vec3(x0, y0, z0),
                Vec3(x0, y0, z1),
                if (this.coloredCornerStroke) ARGB.multiply(color, -8947713) else color,
                this.style.strokeWidth
            )

            primitives.addLine(Vec3(x1, y0, z0), Vec3(x1, y1, z0), color, this.style.strokeWidth)
            primitives.addLine(Vec3(x1, y1, z0), Vec3(x0, y1, z0), color, this.style.strokeWidth)
            primitives.addLine(Vec3(x0, y1, z0), Vec3(x0, y1, z1), color, this.style.strokeWidth)
            primitives.addLine(Vec3(x0, y1, z1), Vec3(x0, y0, z1), color, this.style.strokeWidth)
            primitives.addLine(Vec3(x0, y0, z1), Vec3(x1, y0, z1), color, this.style.strokeWidth)
            primitives.addLine(Vec3(x1, y0, z1), Vec3(x1, y0, z0), color, this.style.strokeWidth)
            primitives.addLine(Vec3(x0, y1, z1), Vec3(x1, y1, z1), color, this.style.strokeWidth)
            primitives.addLine(Vec3(x1, y0, z1), Vec3(x1, y1, z1), color, this.style.strokeWidth)
            primitives.addLine(Vec3(x1, y1, z0), Vec3(x1, y1, z1), color, this.style.strokeWidth)
        }
    }

}