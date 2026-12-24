package net.thebrokenscript.brokencore.impl.debug.util.system

import com.mojang.blaze3d.platform.GlStateManager
import org.lwjgl.opengl.GL11

class DeviceInfo(
    val name: String,
    val vendorName: String,
    val driverInfo: String,
    val backendName: String,
    val type: DeviceType,
) {
    companion object {
        private var current: DeviceInfo? = null

        fun get(): DeviceInfo {
            if (current == null) current = load()

            return current!!
        }

        private fun load(): DeviceInfo {
            val renderer = GlStateManager._getString(GL11.GL_RENDERER)
            val vendor = GlStateManager._getString(GL11.GL_VENDOR)

            return DeviceInfo(
                renderer,
                vendor,
                GlStateManager._getString(GL11.GL_VERSION),
                "OpenGL",
                DeviceType.guess(renderer, vendor)
            )
        }
    }
}