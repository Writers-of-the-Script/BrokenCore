package net.thebrokenscript.brokencore.impl.debug.gizmos

import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.util.ARGB
import java.util.*


@JvmRecord
data class TextGizmo(val pos: Vec3, val text: String, val style: Style) : Gizmo {
    override fun emit(primitives: GizmoPrimitives, alphaMultiplier: Float) {
        val newStyle = if (alphaMultiplier < 1.0f) {
            Style(ARGB.multiplyAlpha(this.style.color, alphaMultiplier), this.style.scale, this.style.adjustLeft)
        } else {
            this.style
        }

        primitives.addText(this.pos, this.text, newStyle)
    }

    @JvmRecord
    data class Style(val color: Int, val scale: Float, val adjustLeft: OptionalDouble) {
        fun withScale(scale: Float): Style = Style(this.color, scale, this.adjustLeft)

        fun withLeftAlignment(adjustLeft: Float): Style =
            Style(this.color, this.scale, OptionalDouble.of(adjustLeft.toDouble()))

        companion object {
            const val DEFAULT_SCALE: Float = 0.32f

            fun whiteAndCentered(): Style = Style(-1, DEFAULT_SCALE, OptionalDouble.empty())
            fun forColorAndCentered(argb: Int): Style = Style(argb, DEFAULT_SCALE, OptionalDouble.empty())
            fun forColor(argb: Int): Style = Style(argb, DEFAULT_SCALE, OptionalDouble.of(0.0))
        }
    }
}