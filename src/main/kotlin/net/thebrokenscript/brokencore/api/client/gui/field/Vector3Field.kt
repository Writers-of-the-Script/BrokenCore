package net.thebrokenscript.brokencore.api.client.gui.field

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.gui.abstr.AbstractGuiNode2D
import net.thebrokenscript.brokencore.api.client.gui.container.HBoxContainer
import net.thebrokenscript.brokencore.api.client.gui.settings.SpriteScalingSettings
import org.joml.Vector3d
import org.joml.Vector3f
import org.joml.Vector3i

class Vector3Field(bgTexture: ResourceLocation, bgScaling: SpriteScalingSettings) : AbstractGuiNode2D() {
    val box = addChild(HBoxContainer(2))
    val xField = box.addChild(DecimalField(bgTexture, bgScaling, "X"))
    val yField = box.addChild(DecimalField(bgTexture, bgScaling, "Y"))
    val zField = box.addChild(DecimalField(bgTexture, bgScaling, "Z"))

    init {
        xField.changeCallback = {
            changeCallback(it, yField.text, zField.text)
        }
        yField.changeCallback = {
            changeCallback(xField.text, it, zField.text)
        }
        zField.changeCallback = {
            changeCallback(xField.text, yField.text, it)
        }
    }

    var changeCallback: (x: String, y: String, z: String) -> Unit = {_,_,_->}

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
    var floatValue: Vector3f
        get() = Vector3f(xField.floatValue, yField.floatValue, zField.floatValue)
        set(v) {
            xField.floatValue = v.x
            yField.floatValue = v.y
            zField.floatValue = v.z
        }
    var doubleValue: Vector3d
        get() = Vector3d(xField.doubleValue, yField.doubleValue, zField.doubleValue)
        set(v) {
            xField.doubleValue = v.x
            yField.doubleValue = v.y
            zField.doubleValue = v.z
        }
    var intValue: Vector3i
        get() = Vector3i(xField.intValue, yField.intValue, zField.intValue)
        set(v) {
            xField.intValue = v.x
            yField.intValue = v.y
            zField.intValue = v.z
        }

}