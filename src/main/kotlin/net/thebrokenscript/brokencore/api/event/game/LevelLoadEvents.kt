package net.thebrokenscript.brokencore.api.event.game

import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.event.GameEvent

object LevelLoadEvents {
    @JvmField
    val LOAD = GameEvent<Data>()

    open class Data(val level: Level)
}