package net.thebrokenscript.brokencore.impl.debug.util

import net.minecraft.Util
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import org.joml.Vector3f
import org.joml.Vector3fc
import org.joml.Vector4f
import org.joml.Vector4fc
import kotlin.math.*

@Suppress("unused")
object ARGB {
    private const val LINEAR_CHANNEL_DEPTH = 1024

    private val SRGB_TO_LINEAR = Util.make(ShortArray(256)) { lookup ->
        for (i in lookup.indices) {
            val channel = i / 255.0f

            lookup[i] = (computeSrgbToLinear(channel) * 1023.0f).roundToLong().toShort()
        }
    }

    private val LINEAR_TO_SRGB = Util.make(ByteArray(1024)) { lookup ->
        for (i in lookup.indices) {
            val channel = i / 1023.0f

            lookup[i] = (computeLinearToSrgb(channel) * 255.0f).roundToLong().toByte()
        }
    }

    private fun computeSrgbToLinear(x: Float) =
        if (x >= 0.04045f) ((x + 0.055) / 1.055).pow(2.4).toFloat() else x / 12.92f

    private fun computeLinearToSrgb(x: Float) =
        if (x >= 0.0031308f) (1.055 * x.toDouble().pow(0.4166666666666667) - 0.055).toFloat() else 12.92f * x

    fun srgbToLinearChannel(srgb: Int) = SRGB_TO_LINEAR[srgb] / 1023.0f
    fun linearToSrgbChannel(linear: Float) = LINEAR_TO_SRGB[Mth.floor(linear * 1023.0f)].toInt() and 0xFF

    fun meanLinear(srgb1: Int, srgb2: Int, srgb3: Int, srgb4: Int) = color(
        (alpha(srgb1) + alpha(srgb2) + alpha(srgb3) + alpha(srgb4)) / 4,
        linearChannelMean(red(srgb1), red(srgb2), red(srgb3), red(srgb4)),
        linearChannelMean(green(srgb1), green(srgb2), green(srgb3), green(srgb4)),
        linearChannelMean(blue(srgb1), blue(srgb2), blue(srgb3), blue(srgb4))
    )

    private fun linearChannelMean(c1: Int, c2: Int, c3: Int, c4: Int): Int {
        val linear = (SRGB_TO_LINEAR[c1] + SRGB_TO_LINEAR[c2] + SRGB_TO_LINEAR[c3] + SRGB_TO_LINEAR[c4]) / 4

        return LINEAR_TO_SRGB[linear].toInt() and 0xFF
    }

    fun alpha(color: Int): Int = color ushr 24
    fun red(color: Int): Int = color shr 16 and 0xFF
    fun green(color: Int): Int = color shr 8 and 0xFF
    fun blue(color: Int): Int = color and 0xFF

    fun color(alpha: Int, red: Int, green: Int, blue: Int): Int =
        (alpha and 0xFF) shl 24 or ((red and 0xFF) shl 16) or ((green and 0xFF) shl 8) or (blue and 0xFF)

    fun color(red: Int, green: Int, blue: Int): Int = color(255, red, green, blue)

    fun color(vec: Vec3): Int = color(
        as8BitChannel(vec.x().toFloat()), as8BitChannel(vec.y().toFloat()), as8BitChannel(vec.z().toFloat())
    )

    fun multiply(lhs: Int, rhs: Int): Int = if (lhs == -1) {
        rhs
    } else {
        if (rhs == -1) lhs else color(
            alpha(lhs) * alpha(rhs) / 255,
            red(lhs) * red(rhs) / 255,
            green(lhs) * green(rhs) / 255,
            blue(lhs) * blue(rhs) / 255
        )
    }

    fun multiply(lhs: Vector3fc, rhs: Vector3fc): Vector3fc =
        if (lhs.x() == 1.0f && lhs.y() == 1.0f && lhs.z() == 1.0f) {
            rhs
        } else {
            (if (rhs.x() == 1.0f && rhs.y() == 1.0f && rhs.z() == 1.0f) lhs else lhs.mul(rhs, Vector3f()))
        }

    fun multiply(lhs: Vector4fc, rhs: Vector4fc): Vector4fc =
        if (lhs.x() == 1.0f && lhs.y() == 1.0f && lhs.z() == 1.0f && lhs.w() == 1.0f) {
            rhs
        } else {
            (if (rhs.x() == 1.0f && rhs.y() == 1.0f && rhs.z() == 1.0f && rhs.w() == 1.0f) lhs else lhs.mul(
                rhs, Vector4f()
            ))
        }

    fun addRgb(lhs: Int, rhs: Int): Int = color(
        alpha(lhs), min(red(lhs) + red(rhs), 255), min(green(lhs) + green(rhs), 255), min(blue(lhs) + blue(rhs), 255)
    )

    fun addRgb(lhs: Vector3fc, rhs: Vector3fc): Vector3fc =
        Vector3f(min(lhs.x() + rhs.x(), 1.0f), min(lhs.y() + rhs.y(), 1.0f), min(lhs.z() + rhs.z(), 1.0f))

    fun addRgb(lhs: Vector4fc, rhs: Vector3fc): Vector4fc = Vector4f(
        min(lhs.x() + rhs.x(), 1.0f), min(lhs.y() + rhs.y(), 1.0f), min(lhs.z() + rhs.z(), 1.0f), lhs.w()
    )

    fun subtractRgb(lhs: Int, rhs: Int): Int = color(
        alpha(lhs), max(red(lhs) - red(rhs), 0), max(green(lhs) - green(rhs), 0), max(blue(lhs) - blue(rhs), 0)
    )

    fun subtractRgb(lhs: Vector3fc, rhs: Vector3fc): Vector3fc =
        Vector3f(max(lhs.x() - rhs.x(), 0.0f), max(lhs.y() - rhs.y(), 0.0f), max(lhs.z() - rhs.z(), 0.0f))

    fun subtractRgb(lhs: Vector4fc, rhs: Vector3fc): Vector4fc = Vector4f(
        max(lhs.x() - rhs.x(), 0.0f), max(lhs.y() - rhs.y(), 0.0f), max(lhs.z() - rhs.z(), 0.0f), lhs.w()
    )

    fun multiplyAlpha(color: Int, alphaMultiplier: Float): Int = if (color == 0 || alphaMultiplier <= 0.0f) {
        0
    } else {
        if (alphaMultiplier >= 1.0f) color else color(alphaFloat(color) * alphaMultiplier, color)
    }

    fun scaleRGB(color: Int, scale: Float): Int = scaleRGB(color, scale, scale, scale)

    fun scaleRGB(color: Int, scaleR: Float, scaleG: Float, scaleB: Float): Int = color(
        alpha(color),
        Math.clamp((red(color) * scaleR).toInt().toLong(), 0, 255),
        Math.clamp((green(color) * scaleG).toInt().toLong(), 0, 255),
        Math.clamp((blue(color) * scaleB).toInt().toLong(), 0, 255)
    )

    fun scaleRGB(color: Vector3fc, scale: Float): Vector3fc = scaleRGB(color, scale, scale, scale)
    fun scaleRGB(color: Vector4fc, scale: Float): Vector4fc = scaleRGB(color, scale, scale, scale)

    fun scaleRGB(color: Vector3fc, scaleR: Float, scaleG: Float, scaleB: Float) = Vector3f(
        Math.clamp(color.x() * scaleR, 0.0f, 1.0f),
        Math.clamp(color.y() * scaleG, 0.0f, 1.0f),
        Math.clamp(color.z() * scaleB, 0.0f, 1.0f)
    )

    fun scaleRGB(color: Vector4fc, scaleR: Float, scaleG: Float, scaleB: Float) = Vector4f(
        Math.clamp(color.x() * scaleR, 0.0f, 1.0f),
        Math.clamp(color.y() * scaleG, 0.0f, 1.0f),
        Math.clamp(color.z() * scaleB, 0.0f, 1.0f),
        color.w()
    )

    fun scaleRGB(color: Int, scale: Int) = color(
        alpha(color),
        Math.clamp(red(color).toLong() * scale / 255L, 0, 255),
        Math.clamp(green(color).toLong() * scale / 255L, 0, 255),
        Math.clamp(blue(color).toLong() * scale / 255L, 0, 255)
    )

    fun greyscale(color: Int): Int {
        val greyscale = (red(color) * 0.3f + green(color) * 0.59f + blue(color) * 0.11f).toInt()

        return color(alpha(color), greyscale, greyscale, greyscale)
    }

    fun greyscale(color: Vector3fc): Vector3fc {
        val greyscale = color.x() * 0.3f + color.y() * 0.59f + color.z() * 0.11f

        return Vector3f(greyscale, greyscale, greyscale)
    }

    fun greyscale(color: Vector4fc): Vector4fc {
        val greyscale = color.x() * 0.3f + color.y() * 0.59f + color.z() * 0.11f

        return Vector4f(greyscale, greyscale, greyscale, color.w())
    }

    fun alphaBlend(destination: Int, source: Int): Int {
        val destinationAlpha = alpha(destination)
        val sourceAlpha = alpha(source)

        if (sourceAlpha == 255) {
            return source
        }

        if (sourceAlpha == 0) {
            return destination
        }

        val alpha = sourceAlpha + destinationAlpha * (255 - sourceAlpha) / 255

        return color(
            alpha,
            alphaBlendChannel(alpha, sourceAlpha, red(destination), red(source)),
            alphaBlendChannel(alpha, sourceAlpha, green(destination), green(source)),
            alphaBlendChannel(alpha, sourceAlpha, blue(destination), blue(source))
        )
    }

    fun alphaBlend(destination: Vector3fc, source: Vector4fc): Vector3fc {
        val sourceAlpha = source.w()

        if (sourceAlpha == 0.0f) {
            return destination
        }

        val sourceRgb = Vector3f().set(source.x(), source.y(), source.z())

        return destination.lerp(sourceRgb, sourceAlpha, sourceRgb)
    }

    fun alphaBlend(destination: Vector4fc, source: Vector4fc): Vector4fc {
        val destinationAlpha = destination.w()
        val sourceAlpha = source.w()

        if (sourceAlpha == 1.0f) {
            return source
        }

        if (sourceAlpha == 0.0f) {
            return destination
        }

        val alpha = sourceAlpha + destinationAlpha * (1.0f - sourceAlpha)

        return Vector4f(
            alphaBlendChannel(alpha, sourceAlpha, destination.x(), source.x()),
            alphaBlendChannel(alpha, sourceAlpha, destination.y(), source.y()),
            alphaBlendChannel(alpha, sourceAlpha, destination.z(), source.z()),
            alpha
        )
    }

    private fun alphaBlendChannel(resultAlpha: Int, sourceAlpha: Int, destination: Int, source: Int): Int =
        (source * sourceAlpha + destination * (resultAlpha - sourceAlpha)) / resultAlpha

    private fun alphaBlendChannel(resultAlpha: Float, sourceAlpha: Float, destination: Float, source: Float): Float =
        (source * sourceAlpha + destination * (resultAlpha - sourceAlpha)) / resultAlpha

    fun srgbLerp(alpha: Float, p0: Int, p1: Int): Int {
        val a = Mth.lerpInt(alpha, alpha(p0), alpha(p1))
        val red = Mth.lerpInt(alpha, red(p0), red(p1))
        val green = Mth.lerpInt(alpha, green(p0), green(p1))
        val blue = Mth.lerpInt(alpha, blue(p0), blue(p1))

        return color(a, red, green, blue)
    }

    fun srgbLerp(alpha: Float, p0: Vector3fc, p1: Vector3fc): Vector3f = p0.lerp(p1, alpha, Vector3f())
    fun srgbLerp(alpha: Float, p0: Vector4fc, p1: Vector4fc): Vector4f = p0.lerp(p1, alpha, Vector4f())

    fun linearLerp(alpha: Float, p0: Int, p1: Int) = color(
        Mth.lerpInt(alpha, alpha(p0), alpha(p1)), LINEAR_TO_SRGB[Mth.lerpInt(
            alpha, SRGB_TO_LINEAR[red(p0)].toInt(), SRGB_TO_LINEAR[red(p1)].toInt()
        )].toInt() and 0xFF, LINEAR_TO_SRGB[Mth.lerpInt(
            alpha, SRGB_TO_LINEAR[green(p0)].toInt(), SRGB_TO_LINEAR[green(p1)].toInt()
        )].toInt() and 0xFF, LINEAR_TO_SRGB[Mth.lerpInt(
            alpha, SRGB_TO_LINEAR[blue(p0)].toInt(), SRGB_TO_LINEAR[blue(p1)].toInt()
        )].toInt() and 0xFF
    )

    fun opaque(color: Int): Int = color or -0x1000000
    fun transparent(color: Int): Int = color and 16777215

    fun color(alpha: Int, rgb: Int): Int = alpha shl 24 or (rgb and 16777215)
    fun color(alpha: Float, rgb: Int): Int = as8BitChannel(alpha) shl 24 or (rgb and 16777215)

    fun white(alpha: Float): Int = as8BitChannel(alpha) shl 24 or 16777215
    fun white(alpha: Int): Int = alpha shl 24 or 16777215

    fun black(alpha: Float): Int = as8BitChannel(alpha) shl 24
    fun black(alpha: Int): Int = alpha shl 24

    fun gray(brightness: Float): Int {
        val channel = as8BitChannel(brightness)

        return color(channel, channel, channel)
    }

    fun colorFromFloat(alpha: Float, red: Float, green: Float, blue: Float): Int =
        color(as8BitChannel(alpha), as8BitChannel(red), as8BitChannel(green), as8BitChannel(blue))

    fun colorFromVector3f(color: Vector3fc): Int =
        color(255, as8BitChannel(color.x()), as8BitChannel(color.y()), as8BitChannel(color.z()))

    fun colorFromVector4f(color: Vector4fc) = color(
        as8BitChannel(color.w()), as8BitChannel(color.x()), as8BitChannel(color.y()), as8BitChannel(color.z())
    )

    fun vector3fFromRGB24(color: Int) = Vector3f(redFloat(color), greenFloat(color), blueFloat(color))

    fun vector4fFromARGB32(color: Int) =
        Vector4f(redFloat(color), greenFloat(color), blueFloat(color), alphaFloat(color))

    fun setVector4fFromARGB32(dest: Vector4f, color: Int): Vector4f =
        dest.set(redFloat(color), greenFloat(color), blueFloat(color), alphaFloat(color))

    fun average(lhs: Int, rhs: Int) = color(
        (alpha(lhs) + alpha(rhs)) / 2,
        (red(lhs) + red(rhs)) / 2,
        (green(lhs) + green(rhs)) / 2,
        (blue(lhs) + blue(rhs)) / 2
    )

    fun as8BitChannel(value: Float): Int = Mth.floor(value * 255.0f)

    fun alphaFloat(color: Int): Float = from8BitChannel(alpha(color))
    fun redFloat(color: Int): Float = from8BitChannel(red(color))
    fun greenFloat(color: Int): Float = from8BitChannel(green(color))
    fun blueFloat(color: Int): Float = from8BitChannel(blue(color))

    private fun from8BitChannel(value: Int): Float = value / 255.0f

    fun toABGR(color: Int): Int = color and -16711936 or ((color and 0xFF0000) shr 16) or ((color and 0xFF) shl 16)
    fun fromABGR(color: Int): Int = toABGR(color)

    fun setBrightness(color: Int, brightness: Float): Int {
        var red = red(color)
        var green = green(color)
        var blue = blue(color)
        val alpha = alpha(color)

        val rgbMax = max(max(red, green), blue)
        val rgbMin = min(min(red, green), blue)
        val rgbConstantRange = (rgbMax - rgbMin).toFloat()

        val saturation: Float = if (rgbMax != 0) {
            rgbConstantRange / rgbMax
        } else {
            0.0f
        }

        var hue: Float

        if (saturation == 0.0f) {
            hue = 0.0f
        } else {
            val constantRed = (rgbMax - red) / rgbConstantRange
            val constantGreen = (rgbMax - green) / rgbConstantRange
            val constantBlue = (rgbMax - blue) / rgbConstantRange

            hue = if (red == rgbMax) {
                constantBlue - constantGreen
            } else if (green == rgbMax) {
                2.0f + constantRed - constantBlue
            } else {
                4.0f + constantGreen - constantRed
            }

            hue /= 6.0f

            if (hue < 0.0f) {
                hue++
            }
        }

        if (saturation == 0.0f) {
            blue = (brightness * 255.0f).roundToInt()
            green = blue
            red = green

            return color(alpha, red, green, blue)
        }

        val colorWheelSegment = (hue - floor(hue.toDouble()).toFloat()) * 6.0f
        val colorWheelOffset = colorWheelSegment - floor(colorWheelSegment.toDouble()).toFloat()
        val primaryColor = brightness * (1.0f - saturation)
        val secondaryColor = brightness * (1.0f - saturation * colorWheelOffset)
        val tertiaryColor = brightness * (1.0f - saturation * (1.0f - colorWheelOffset))

        when (colorWheelSegment.toInt()) {
            0 -> {
                red = (brightness * 255.0f).roundToInt()
                green = (tertiaryColor * 255.0f).roundToInt()
                blue = (primaryColor * 255.0f).roundToInt()
            }

            1 -> {
                red = (secondaryColor * 255.0f).roundToInt()
                green = (brightness * 255.0f).roundToInt()
                blue = (primaryColor * 255.0f).roundToInt()
            }

            2 -> {
                red = (primaryColor * 255.0f).roundToInt()
                green = (brightness * 255.0f).roundToInt()
                blue = (tertiaryColor * 255.0f).roundToInt()
            }

            3 -> {
                red = (primaryColor * 255.0f).roundToInt()
                green = (secondaryColor * 255.0f).roundToInt()
                blue = (brightness * 255.0f).roundToInt()
            }

            4 -> {
                red = (tertiaryColor * 255.0f).roundToInt()
                green = (primaryColor * 255.0f).roundToInt()
                blue = (brightness * 255.0f).roundToInt()
            }

            5 -> {
                red = (brightness * 255.0f).roundToInt()
                green = (primaryColor * 255.0f).roundToInt()
                blue = (secondaryColor * 255.0f).roundToInt()
            }
        }

        return color(alpha, red, green, blue)
    }
}