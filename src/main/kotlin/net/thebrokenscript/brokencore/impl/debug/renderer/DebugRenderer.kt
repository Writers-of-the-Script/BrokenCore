package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.culling.Frustum
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptionGroup

abstract class DebugRenderer(val group: DebugOptionGroup) {
    val minecraft: Minecraft get() = Minecraft.getInstance()

    open val enabled get() = group.enabled

    abstract fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    )
}
