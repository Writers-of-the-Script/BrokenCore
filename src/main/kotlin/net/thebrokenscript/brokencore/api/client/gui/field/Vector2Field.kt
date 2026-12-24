package net.thebrokenscript.brokencore.api.client.gui.field

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.container.HBoxContainer
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings
import org.joml.Vector2d
import org.joml.Vector2f
import org.joml.Vector2i
import org.joml.Vector3d
import org.joml.Vector3f
import org.joml.Vector3i

class Vector2Field(bgTexture: ResourceLocation, bgScaling: SpriteScalingSettings) : AbstractGuiNode2D() {
    val box = addChild(HBoxContainer(2))
    val xField = box.addChild(DecimalField(bgTexture, bgScaling, "X"))
    val yField = box.addChild(DecimalField(bgTexture, bgScaling, "Y"))

    init {
        xField.changeCallback = {
            changeCallback(it, yField.text)
        }
        yField.changeCallback = {
            changeCallback(xField.text, it)
        }
    }

    var changeCallback: (x: String, y: String) -> Unit = {_,_->}

    override var w: Int
        get() = super.w
        set(v) {
            box.w = v
            super.w = v
        }
    override var h: Int
        get() = super.h
        set(v) {
            box.h = v
            super.h = v
        }
    var floatValue: Vector2f
        get() = Vector2f(xField.floatValue, yField.floatValue)
        set(v) {
            xField.floatValue = v.x
            yField.floatValue = v.y
        }
    var doubleValue: Vector2d
        get() = Vector2d(xField.doubleValue, yField.doubleValue)
        set(v) {
            xField.doubleValue = v.x
            yField.doubleValue = v.y
        }
    var intValue: Vector2i
        get() = Vector2i(xField.intValue, yField.intValue)
        set(v) {
            xField.intValue = v.x
            yField.intValue = v.y
        }

}