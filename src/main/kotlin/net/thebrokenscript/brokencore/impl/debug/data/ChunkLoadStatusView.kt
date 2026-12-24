package net.thebrokenscript.brokencore.impl.debug.data

import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.status.ChunkStatus

interface ChunkLoadStatusView {
    fun moveTo(dimension: ResourceKey<Level>, centerChunk: ChunkPos)
    fun get(x: Int, z: Int): ChunkStatus?
    fun radius(): Int
}
