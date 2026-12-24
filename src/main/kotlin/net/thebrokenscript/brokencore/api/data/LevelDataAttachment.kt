package net.thebrokenscript.brokencore.api.data

import net.minecraft.world.level.Level

interface LevelDataAttachment<T> {
    fun get(level: Level): T
    fun set(level: Level, value: T & Any)
    fun getOrNull(level: Level): T?
    fun sync(level: Level)
}
