@file:JvmName("DisplayUtil")

package net.thebrokenscript.brokencore.api.dsl

import com.mojang.math.Transformation
import net.minecraft.world.entity.Display
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.impl.mixin.features.displays.BlockDisplayAccessor
import net.thebrokenscript.brokencore.impl.mixin.features.displays.DisplayAccessor
import net.thebrokenscript.brokencore.impl.mixin.features.displays.TextDisplayAccessor

fun Display.setTransformationServer(transformation: Transformation) {
    entityData.set(DisplayAccessor.`bc$DATA_TRANSLATION_ID`(), transformation.translation)
    entityData.set(DisplayAccessor.`bc$DATA_LEFT_ROTATION_ID`(), transformation.leftRotation)
    entityData.set(DisplayAccessor.`bc$DATA_SCALE_ID`(), transformation.scale)
    entityData.set(DisplayAccessor.`bc$DATA_RIGHT_ROTATION_ID`(), transformation.rightRotation)
}

fun Display.getTransformationServer(): Transformation {
    val translation = entityData.get(DisplayAccessor.`bc$DATA_TRANSLATION_ID`())
    val leftRotation = entityData.get(DisplayAccessor.`bc$DATA_LEFT_ROTATION_ID`())
    val scale = entityData.get(DisplayAccessor.`bc$DATA_SCALE_ID`())
    val rightRotation = entityData.get(DisplayAccessor.`bc$DATA_RIGHT_ROTATION_ID`())

    return Transformation(translation, leftRotation, scale, rightRotation)
}

var Display.transformation: Transformation
    get() = renderState()?.transformation?.get(0f) ?: getTransformationServer()
    set(value) = setTransformationServer(value)

var Display.interpolationDuration
    get() = (this as DisplayAccessor).`bc$getTransformationInterpolationDuration`()
    set(value) = (this as DisplayAccessor).`bc$setTransformationInterpolationDuration`(value)

var Display.interpolationDelay
    get() = (this as DisplayAccessor).`bc$getTransformationInterpolationDelay`()
    set(value) = (this as DisplayAccessor).`bc$setTransformationInterpolationDelay`(value)

var Display.teleportDuration
    get() = (this as DisplayAccessor).`bc$getPosRotInterpolationDuration`()
    set(value) = (this as DisplayAccessor).`bc$setPosRotInterpolationDuration`(value)

var Display.brightness
    get() = (this as DisplayAccessor).`bc$getBrightnessOverride`()
    set(value) = (this as DisplayAccessor).`bc$setBrightnessOverride`(value)

var Display.billboard
    get() = (this as DisplayAccessor).`bc$getBillboardConstraints`()
    set(value) = (this as DisplayAccessor).`bc$setBillboardConstraints`(value)

var Display.BlockDisplay.block: BlockState
    get() = (this as BlockDisplayAccessor).`bc$getBlockState`()
    set(value) = (this as BlockDisplayAccessor).`bc$setBlockState`(value)

var Display.TextDisplay.text
    get() = (this as TextDisplayAccessor).`bc$getText`()
    set(value) = (this as TextDisplayAccessor).`bc$setText`(value)
