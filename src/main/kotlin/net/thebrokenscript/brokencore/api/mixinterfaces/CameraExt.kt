package net.thebrokenscript.brokencore.api.mixinterfaces

import net.thebrokenscript.brokencore.api.client.cutscene.CameraOverrides

@Suppress("PropertyName", "FunctionName")
interface CameraExt {
    var `bc$overrides`: CameraOverrides
    fun `bc$updateOverrides`()
}