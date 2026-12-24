package net.thebrokenscript.brokencore.impl.debug.info

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.level.ChunkPos
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubUpdate
import net.thebrokenscript.brokencore.impl.debug.util.ExtraStreamCodecs

@JvmRecord
data class DebugChunkValue(
    val chunkPos: ChunkPos,
    val update: DebugSubUpdate<*>,
) {
    companion object {
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DebugChunkValue> = StreamCodec.composite(
            ExtraStreamCodecs.CHUNK_POS,
            DebugChunkValue::chunkPos,
            DebugSubUpdate.STREAM_CODEC,
            DebugChunkValue::update,
            ::DebugChunkValue
        )
    }
}