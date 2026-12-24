package net.thebrokenscript.brokencore.api.client.gui.range

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractSlider
import net.thebrokenscript.brokencore.api.client.gui.range.VSlider
import net.thebrokenscript.brokencore.api.client.gui.settings.SliderSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings
import org.joml.Vector2i
import kotlin.math.max
import kotlin.math.min

class HSlider<T: Comparable<T>>(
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
    private fun calcDeltaScalar() = 1f / (w - grabberLength - (this@HSlider.bgScaling.h))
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

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        if (isMouseOver(mouseX.toInt(), mouseY.toInt())) {
            val ofs = Math.clamp(grabber.x - scrollY.toLong() * 4, 0, max(w - grabber.w, 1))
            grabber.x = ofs
            dragBox.x = ofs
            val delta = getLerpDelta()
            changeCallback(getLerpedValue(delta), delta)
        }
        return true
    }

    override var grabberLength: Int = 12
        set(value) {
            grabber.w = value
            dragBox.w = min(value, grabber.w)
            field = value
            deltaScalar = calcDeltaScalar()
        }

    override var h: Int
        get() = super.h
        set(value) {
            super.h = value
            grabber.h = value
            dragBox.h = value
        }
    override var w: Int
        get() = super.w
        set(value) {
            if (value != w) {
                deltaScalar = calcDeltaScalar()
                super.w = max(grabberLength, value)
            } else super.w = max(grabberLength, value)
        }
    override fun grabberMoved(
        localMouseX: Int,
        localMouseY: Int,
        localClickX: Int,
        localClickY: Int
    ): Vector2i {
        val ofs = Math.clamp((localMouseX - localClickX - globalX).toLong(), 0, max(w - grabber.w, 1))
        return Vector2i(ofs, 0)
    }
    override fun resetGrabber() {
        if (grabber.x != 0) {
            grabber.x = 0
            dragBox.x = 0
            changeCallback(getLerpedValue(0f), 0f)
        }
    }

    override fun getLerpDelta() = grabber.x * deltaScalar
}