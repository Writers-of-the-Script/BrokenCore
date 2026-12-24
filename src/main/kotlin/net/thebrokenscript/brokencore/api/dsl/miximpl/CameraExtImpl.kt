package net.thebrokenscript.brokencore.api.dsl.miximpl

import net.minecraft.client.Camera
import net.thebrokenscript.brokencore.api.mixinterfaces.CameraExt

var Camera.overrides
    get() = (this as CameraExt).`bc$overrides`
    set(value) {
        (this as CameraExt).`bc$overrides` = value
    }

fun Camera.updateOverrides() = (this as CameraExt).`bc$updateOverrides`()
