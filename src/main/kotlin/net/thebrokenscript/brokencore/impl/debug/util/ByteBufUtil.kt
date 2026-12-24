package net.thebrokenscript.brokencore.impl.debug.util

import io.netty.buffer.ByteBuf
import net.minecraft.world.level.ChunkPos
import net.thebrokenscript.brokencore.api.dsl.void

object ByteBufUtil {
    fun readChunkPos(input: ByteBuf) = ChunkPos(input.readLong())
    fun writeChunkPos(output: ByteBuf, chunkPos: ChunkPos) = output.writeLong(chunkPos.toLong()).void()
}