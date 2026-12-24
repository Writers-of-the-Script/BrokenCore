package net.thebrokenscript.brokencore.impl.debug.info

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.level.ChunkPos
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubUpdate
import net.thebrokenscript.brokencore.impl.debug.util.ExtraStreamCodecs

@JvmRecord
data class DebugEntityValue(
    val entityId: Int,
    val update: DebugSubUpdate<*>,
) {
    companion object {
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DebugEntityValue> = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            DebugEntityValue::entityId,
            DebugSubUpdate.STREAM_CODEC,
            DebugEntityValue::update,
            ::DebugEntityValue
        )
    }
}