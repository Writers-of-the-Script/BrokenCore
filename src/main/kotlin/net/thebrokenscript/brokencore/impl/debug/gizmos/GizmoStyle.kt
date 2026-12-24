package net.thebrokenscript.brokencore.impl.debug.gizmos

import net.thebrokenscript.brokencore.impl.debug.util.ARGB

@JvmRecord
data class GizmoStyle(val stroke: Int, val strokeWidth: Float, val fill: Int) {
    fun hasFill(): Boolean = this.fill != 0
    fun hasStroke(): Boolean = this.stroke != 0 && this.strokeWidth > 0.0f
    fun multipliedStroke(alphaMultiplier: Float): Int = ARGB.multiplyAlpha(this.stroke, alphaMultiplier)
    fun multipliedFill(alphaMultiplier: Float): Int = ARGB.multiplyAlpha(this.fill, alphaMultiplier)

    companion object {
        private const val DEFAULT_WIDTH = 2.5f

        fun stroke(argb: Int): GizmoStyle = GizmoStyle(argb, DEFAULT_WIDTH, 0)
        fun stroke(argb: Int, width: Float): GizmoStyle = GizmoStyle(argb, width, 0)
        fun fill(argb: Int): GizmoStyle = GizmoStyle(0, 0.0f, argb)

        fun strokeAndFill(stroke: Int, strokeWidth: Float, fill: Int): GizmoStyle =
            GizmoStyle(stroke, strokeWidth, fill)
    }
}