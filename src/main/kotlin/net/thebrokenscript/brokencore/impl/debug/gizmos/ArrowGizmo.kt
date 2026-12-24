package net.thebrokenscript.brokencore.impl.debug.gizmos

import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.dsl.norm
import net.thebrokenscript.brokencore.impl.debug.util.ARGB
import org.joml.Quaternionf
import org.joml.Vector3f

@JvmRecord
data class ArrowGizmo(val start: Vec3, val end: Vec3, val color: Int, val width: Float) : Gizmo {
    companion object {
        const val DEFAULT_WIDTH: Float = 2.5f
    }

    override fun emit(primitives: GizmoPrimitives, alphaMultiplier: Float) {
        val color = ARGB.multiplyAlpha(color, alphaMultiplier)

        primitives.addLine(start, end, color, width)

        val rotation = Quaternionf().rotationTo(Vector3f(1f, 0f, 0f), end.subtract(start).toVector3f().norm)
        val len = Mth.clamp(end.distanceTo(start).toFloat() * 0.1f, 0.1f, 1f)

        val tips = arrayOf(
            rotation.transform(-len, len, 0f, Vector3f()),
            rotation.transform(-len, 0f, len, Vector3f()),
            rotation.transform(-len, -len, 0f, Vector3f()),
            rotation.transform(-len, 0f, -len, Vector3f()),
        )

        for (tip in tips) {
            primitives.addLine(end.add(tip.x.toDouble(), tip.y.toDouble(), tip.z.toDouble()), end, color, width)
        }
    }
}
