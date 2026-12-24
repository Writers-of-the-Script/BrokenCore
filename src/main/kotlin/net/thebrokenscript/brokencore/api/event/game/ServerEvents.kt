package net.thebrokenscript.brokencore.api.event.game

import net.minecraft.server.MinecraftServer
import net.thebrokenscript.brokencore.api.event.GameEvent

object ServerEvents {
    @JvmField
    val START = GameEvent<Data>()

    @JvmField
    val STOP = GameEvent<Data>()

    @JvmField
    val TICK_START = GameEvent<Data>()

    @JvmField
    val TICK_END = GameEvent<Data>()

    open class Data(val server: MinecraftServer)
}
