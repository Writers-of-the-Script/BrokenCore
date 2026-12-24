@file:JvmName("SideUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.client.Minecraft
import net.minecraft.client.server.IntegratedServer
import net.minecraft.server.MinecraftServer
import net.minecraft.server.dedicated.DedicatedServer
import net.minecraft.world.entity.Entity
import kotlin.reflect.KProperty

class OnlyIfAvailable<T>(available: Boolean, ctor: () -> T) {
    private val value = if (available) ctor() else null

    operator fun getValue(thisRef: Any, property: KProperty<*>): T? = value
}

class OnlyIfAvailableMut<T>(available: Boolean, ctor: () -> T) {
    private var value = if (available) ctor() else null

    operator fun getValue(thisRef: Any, property: KProperty<*>): T? = value

    operator fun setValue(thisRef: Any, property: KProperty<*>, new: T?) {
        value = new
    }
}

fun client(func: (mc: Minecraft) -> Unit) {
    if (isClient) func(MC)
}

fun singleplayerClient(func: (server: IntegratedServer) -> Unit) = MC_INTEGRATED_SERVER?.let {
    func(it)
}
fun server(func: (server: MinecraftServer) -> Unit) = MC_SERVER?.let {
    func(it)
}
fun dedicatedServer(func: (server: DedicatedServer) -> Unit) = MC_DEDICATED_SERVER?.let {
    func(it as DedicatedServer)
}
fun <T> Entity.clientSide(ctor: () -> T) = OnlyIfAvailable(level().isClientSide, ctor)
fun <T> Entity.clientSideMut(ctor: () -> T) = OnlyIfAvailableMut(level().isClientSide, ctor)

fun <T> Entity.serverSide(ctor: () -> T) = OnlyIfAvailable(!level().isClientSide, ctor)
fun <T> Entity.serverSideMut(ctor: () -> T) = OnlyIfAvailableMut(!level().isClientSide, ctor)

val isClient get() = MC_DEDICATED_SERVER == null
val isServer get() = !isClient

var CURRENT_SERVER: MinecraftServer? = null
    internal set
val MC_SERVER get() = MC_DEDICATED_SERVER ?: MC.singleplayerServer
val MC_INTEGRATED_SERVER get() = if (isClient) MC.singleplayerServer else null
var MC_DEDICATED_SERVER: MinecraftServer? = null
    set(v) {
        val walker = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
        if (MinecraftServer::class.java.isAssignableFrom(walker.callerClass)) field = v
        else throw IllegalCallerException("Cannot set MC_SERVER")
    }
