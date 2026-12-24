package net.thebrokenscript.brokencore.impl.compat.immersivePtl

import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import java.lang.invoke.MethodHandle
import java.lang.invoke.MethodHandles
import java.lang.invoke.MethodType

object ImmPtlCompat {
    private val isRenderingHandle: MethodHandle? by lazy {
        if (!PlatformUtil.isModLoadedEarly("immersive_portals_core")) return@lazy null
        runCatching {
            val cls = Class.forName("qouteall.imm_ptl.core.render.context_management.PortalRendering")
            MethodHandles.publicLookup().findStatic(
                cls, "isRendering", MethodType.methodType(Boolean::class.javaPrimitiveType)
            )
        }.getOrNull()
    }

    @JvmStatic
    fun isRenderingPortal(): Boolean {
        val handle = isRenderingHandle ?: return false
        return runCatching { handle.invokeExact() as Boolean }.getOrDefault(false)
    }
}