package net.thebrokenscript.brokencore.api.platform

class CancelProxy(private val setCanceled: (Boolean) -> Unit, private val getCanceled: () -> Boolean) {
    var isCanceled
        set(value) = setCanceled(value)
        get() = getCanceled()
}
