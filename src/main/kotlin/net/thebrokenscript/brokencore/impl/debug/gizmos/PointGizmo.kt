package net.thebrokenscript.brokencore.impl.debug.gizmos

import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.util.ARGB

@JvmRecord
data class PointGizmo(val pos: Vec3, val color: Int, val size: Float) : Gizmo {
    override fun emit(primitives: GizmoPrimitives, alphaMultiplier: Float) {
        primitives.addPoint(pos, ARGB.multiplyAlpha(color, alphaMultiplier), size)
    }
}
