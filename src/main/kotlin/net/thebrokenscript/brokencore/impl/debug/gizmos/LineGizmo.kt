package net.thebrokenscript.brokencore.impl.debug.gizmos

import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.util.ARGB

@JvmRecord
data class LineGizmo(val start: Vec3, val end: Vec3, val color: Int, val width: Float) : Gizmo {
    override fun emit(primitives: GizmoPrimitives, alphaMultiplier: Float) {
        primitives.addLine(start, end, ARGB.multiplyAlpha(color, alphaMultiplier), width)
    }
}