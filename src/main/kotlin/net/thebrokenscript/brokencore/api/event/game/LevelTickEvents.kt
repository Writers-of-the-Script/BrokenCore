package net.thebrokenscript.brokencore.api.event.game

import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.event.GameEvent

object LevelTickEvents {
    @JvmField
    val PRE = GameEvent<Data>()

    @JvmField
    val POST = GameEvent<Data>()

    open class Data(val level: Level)
}