package net.thebrokenscript.brokencore.api.util

fun interface InstanceConsumer<I> {
    fun I.accept()
}
