package net.thebrokenscript.brokencore.api.util

import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData
import net.minecraft.server.level.ServerChunkCache
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.ChunkAccess
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.chunk.status.ChunkStatus
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

object WrongChunkGetter {

    val wrongChunks = hashMapOf<ChunkPos, LevelChunk>()

    var i = 0
    @JvmStatic
    fun getWrongChunk(level: Level, x: Int, z: Int, sourceChunk: LevelChunk): LevelChunk {
        if (level.isClientSide) return sourceChunk
        if (level.dimension() == Level.NETHER) return sourceChunk
        if (x in -2..2 && z in -2..2) {
            val server = level.server ?: return sourceChunk
            val serverLevel = server.getLevel(Level.NETHER) ?: return sourceChunk
            return serverLevel.getChunk(x, z) ?: sourceChunk
        }
        return sourceChunk
    }



}