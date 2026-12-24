package net.thebrokenscript.brokencore.api.util

import org.joml.Vector4f
import kotlin.math.roundToInt

object Colors {
    fun splitRgba(color: Int): Vector4f {
        val r = (color shr 24) and 0xFF
        val g = (color shr 16) and 0xFF
        val b = (color shr 8) and 0xFF
        val a = color and 0xFF

        return Vector4f(r / 255f, g / 255f, b / 255f, a / 255f)
    }

    fun splitArgb(color: Int): Vector4f {
        val a = (color shr 24) and 0xFF
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF

        return Vector4f(r / 255f, g / 255f, b / 255f, a / 255f)
    }

    fun splitRgb(color: Int): Vector4f {
        val r = (color shr 16) and 0xFF
        val g = (color shr 8) and 0xFF
        val b = color and 0xFF

        return Vector4f(r / 255f, g / 255f, b / 255f, 1f)
    }

    fun lerp(progress: Float, a: Int, b: Int): Int {
        val ar = (a shr 16) and 0xFF
        val ag = (a shr 8) and 0xFF
        val ab = a and 0xFF

        val br = (b shr 16) and 0xFF
        val bg = (b shr 8) and 0xFF
        val bb = b and 0xFF

        val cr = (ar * progress + br * (1f - progress)).roundToInt()
        val cg = (ag * progress + bg * (1f - progress)).roundToInt()
        val cb = (ab * progress + bb * (1f - progress)).roundToInt()

        return (cr shl 16) or (cg shl 8) or cb
    }
}