package net.thebrokenscript.brokencore.fabric

import net.thebrokenscript.brokencore.api.platform.CameraAngles

object FabricCameraAngles {
    private val listeners = ArrayList<(CameraAngles) -> Unit>()

    fun add(listener: (CameraAngles) -> Unit) {
        listeners += listener
    }

    @JvmStatic
    fun fire(angles: CameraAngles): Boolean {
        if (listeners.isEmpty()) return false
        for (l in listeners) l(angles)
        return true
    }
}