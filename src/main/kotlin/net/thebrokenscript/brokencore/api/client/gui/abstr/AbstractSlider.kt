package net.thebrokenscript.brokencore.api.client.gui.abstr

import net.minecraft.client.gui.components.Renderable
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.impl.Hoverable
import net.thebrokenscript.brokencore.api.client.gui.misc.DragBox
import net.thebrokenscript.brokencore.api.client.gui.misc.GuiSprite
import net.thebrokenscript.brokencore.api.client.gui.settings.SliderSettings
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings
import net.thebrokenscript.brokencore.api.util.math.*
import org.joml.Vector2i

abstract class AbstractSlider<T: Comparable<T>>(
    var range: ClosedRange<T>,
    var step: T,
    val bgScaling: SpriteScalingSettings,
    bgSprite: ResourceLocation,
    val grabberScaling: SpriteScalingSettings,
    val grabberNormal: ResourceLocation,
    val grabberHovered: ResourceLocation,
    val grabberHeld: ResourceLocation,
    protected val changeCallback: (newValue: T, delta: Float) -> Unit
) : AbstractGuiNode2D(), GuiEventListener, Hoverable, Renderable {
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

    /**
     * by default this is used in [getLerpDelta] to simply return the provided delta if the range is 0f to 1f
     */
    protected val autoDelta =
        range is ClosedFloatingPointRange<*> && step is Float && range.start == 0f && range.endInclusive == 1f

    override var hovered = false
    private var grabberIsHovered = false
    private var grabberPressed = false
    abstract var grabberLength: Int
    protected val dragBox = DragBox { localClickPos, localPos ->
        val newPos = grabberMoved(localPos.x, localPos.y, localClickPos.x, localClickPos.y)
        grabber.x = newPos.x
        grabber.y = newPos.y
        x = newPos.x - grabber.x
        y = newPos.y - grabber.y
        val delta = getLerpDelta()
        val value = getLerpedValue(delta)
        changeCallback(value, delta)
    }
    val grabber: GuiSprite = run {
        val grabberSprite = GuiSprite(grabberNormal, grabberScaling)
        grabberSprite.addChild(dragBox)
        grabberSprite
    }
    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        baseMouseMoved(mouseX, mouseY)
    }
    fun baseMouseMoved(mouseX: Double,mouseY: Double) {
        dragBox.mouseMoved(mouseX, mouseY)
        if (isMouseOver(mouseX, mouseY) && !hovered)
            mouseEntered(mouseX.toInt(), mouseY.toInt())
        else if (hovered)
            mouseExited(mouseX.toInt(), mouseY.toInt())
        grabberIsHovered = grabber.isMouseOver(mouseX , mouseY )
        updateSprite()
    }
    private fun updateSprite() {
        val sprite = if (grabberPressed) grabberHeld
        else if (grabberIsHovered) grabberHovered
        else grabberNormal
        if (sprite !== grabber.sprite) grabber.sprite = sprite
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (button == 0) grabberPressed = grabberIsHovered
        updateSprite()
        dragBox.mouseClicked(mouseX, mouseY, button)
        return super.mouseClicked(mouseX, mouseY, button)
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (button == 0) grabberPressed = false
        updateSprite()
        dragBox.mouseReleased(mouseX, mouseY, button)
        return super.mouseReleased(mouseX, mouseY, button)
    }

    val bg: GuiSprite = run {
        val bg = GuiSprite(bgSprite, bgScaling)
        bg.addChild(grabber)
        addChild(bg)
        bg
    }
    override var w: Int
        get() = super.w
        set(value) {
            bg.w = value
            super.w = value
        }
    override var h: Int
        get() = super.h
        set(value) {
            bg.h = value
            super.h = value
        }

    abstract fun resetGrabber()

    abstract fun getLerpDelta(): Float
    abstract fun grabberMoved(localMouseX: Int, localMouseY: Int, localClickX: Int, localClickY: Int): Vector2i
    @Suppress("UNCHECKED_CAST")
    open fun getLerpedValue(delta: Float): T {
        if (autoDelta) return Math.clamp(delta, 0f, 1f) as T
        val delta = Math.clamp(delta, 0f, 1f)
        val lerped = lerpN(delta, range.start as Number, range.endInclusive as Number)
        val sign = (if (lerped.toFloat() >= 0) 1 else -1) as T
        val absolute = absN(lerped)
        return ((absolute - (absolute % step as Number)) * sign as Number) as T
    }

    override fun getRectangle() = super<AbstractGuiNode2D>.getRectangle()
    override fun setFocused(focused: Boolean) {}
    override fun isFocused() = false

}