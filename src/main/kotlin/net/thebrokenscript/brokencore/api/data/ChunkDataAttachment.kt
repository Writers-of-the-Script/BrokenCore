package net.thebrokenscript.brokencore.api.data

import net.minecraft.world.level.chunk.ChunkAccess

interface ChunkDataAttachment<T> {
    fun get(chunk: ChunkAccess): T
    fun set(chunk: ChunkAccess, value: T & Any)
    fun getOrNull(chunk: ChunkAccess): T?
    fun sync(chunk: ChunkAccess)
}
