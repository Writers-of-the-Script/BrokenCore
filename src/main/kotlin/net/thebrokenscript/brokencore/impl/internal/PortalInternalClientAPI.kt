package net.thebrokenscript.brokencore.impl.internal

import java.util.function.BooleanSupplier

object PortalInternalClientAPI {
    private var renderCheck: BooleanSupplier? = null

    fun registerRenderCheck(check: BooleanSupplier) {
        renderCheck = check
    }

    @JvmStatic
    @JvmName("internalIsPortalRendering")
    internal fun isPortalRendering(): Boolean =
        renderCheck?.asBoolean ?: false
}