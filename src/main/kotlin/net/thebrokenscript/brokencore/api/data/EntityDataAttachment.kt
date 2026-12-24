package net.thebrokenscript.brokencore.api.data

import net.minecraft.world.entity.Entity

interface EntityDataAttachment<T> {
    fun get(entity: Entity): T
    fun set(entity: Entity, value: T & Any)
    fun getOrNull(entity: Entity): T?
    fun sync(entity: Entity)
}
