package net.thebrokenscript.brokencore.impl.debug.info

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec


@JvmRecord
data class DebugGameEventListenerInfo(val listenerRadius: Int) {
    companion object {
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DebugGameEventListenerInfo> = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, DebugGameEventListenerInfo::listenerRadius, ::DebugGameEventListenerInfo
        )
    }
}
