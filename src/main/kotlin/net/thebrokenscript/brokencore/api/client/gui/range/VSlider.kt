package net.thebrokenscript.brokencore.api.client.gui.range

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractSlider
import net.thebrokenscript.brokencore.api.client.gui.settings.SliderSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings
import org.joml.Vector2i
import kotlin.math.max
import kotlin.math.min

class VSlider<T: Comparable<T>>(
    range: ClosedRange<T>,
    step: T,
    bgScaling: SpriteScalingSettings,
    bgSprite: ResourceLocation,
    grabberScaling: SpriteScalingSettings,
    grabberNormal: ResourceLocation,
    grabberHovered: ResourceLocation,
    grabberHeld: ResourceLocation,
    changeCallback: (newValue: T, delta: Float) -> Unit = {_, _ ->}
) : AbstractSlider<T>(range, step, bgScaling, bgSprite, grabberScaling, grabberNormal, grabberHovered, grabberHeld, changeCallback) {
    private var deltaScalar = calcDeltaScalar()
    private fun calcDeltaScalar() = 1f / (h - grabberLength - (this@VSlider.bgScaling.h))

    constructor(
        range: ClosedRange<T>,
        step: T,
        sliderSettings: SliderSettings,
        changeCallback: (newValue: T, delta: Float) -> Unit
    ) : this(
        range,
        step,
        sliderSettings.bgScaling,
        sliderSettings.bgSprite,
        sliderSettings.grabberScaling,
        sliderSettings.grabberNormal,
        sliderSettings.grabberHovered,
        sliderSettings.grabberHeld,
        changeCallback
    )
    override var grabberLength: Int = 12
        set(value) {
            grabber.h = value
            dragBox.h = min(value, grabber.h)
            field = value
            deltaScalar = calcDeltaScalar()
        }

    override var w: Int
        get() = super.w
        set(value) {
            super.w = value
            grabber.w = value
            dragBox.w = value
        }
    override var h: Int
        get() = super.h
        set(value) {
            if (value != h) {
                super.h = max(grabberLength, value)
                deltaScalar = calcDeltaScalar()
            } else super.h = max(grabberLength, value)
        }
    override fun grabberMoved(
        localMouseX: Int,
        localMouseY: Int,
        localClickX: Int,
        localClickY: Int
    ): Vector2i {
        val ofs = Math.clamp((localMouseY - localClickY - globalY).toLong(), 0, max(h - grabber.h, 1))
        return Vector2i(0, ofs)
    }
    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        if (isMouseOver(mouseX.toInt(), mouseY.toInt())) {
            val ofs = Math.clamp(grabber.y - scrollY.toLong() * 4, 0, max(h - grabber.h, 1))
            grabber.y = ofs
            dragBox.y = ofs
            val delta = getLerpDelta()
            changeCallback(getLerpedValue(delta), delta)
        }
        return true
    }

    override fun resetGrabber() {
        if (grabber.y != 0) {
            grabber.y = 0
            dragBox.y = 0
            changeCallback(getLerpedValue(0f), 0f)
        }
    }
    override fun getLerpDelta() = grabber.y * deltaScalar
}