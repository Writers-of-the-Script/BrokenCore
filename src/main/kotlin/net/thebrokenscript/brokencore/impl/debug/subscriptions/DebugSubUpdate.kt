package net.thebrokenscript.brokencore.impl.debug.subscriptions

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.thebrokenscript.brokencore.impl.debug.DebugRegistries
import java.util.*

@JvmRecord
data class DebugSubUpdate<T>(val subscription: DebugSubscription<T>, val value: Optional<T>) {
    companion object {
        @JvmStatic
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DebugSubUpdate<*>> =
            ByteBufCodecs
                .registry(DebugRegistries.DEBUG_SUBSCRIPTION_KEY)
                .dispatch(DebugSubUpdate<*>::subscription) { streamCodec(it) }

        @Suppress("UNCHECKED_CAST")
        private fun <T> streamCodec(sub: DebugSubscription<T>): StreamCodec<RegistryFriendlyByteBuf, DebugSubUpdate<T>> =
            ByteBufCodecs
                .optional(sub.valueStreamCodec!! as StreamCodec<RegistryFriendlyByteBuf, T>)
                .map({ DebugSubUpdate(sub, it) }, DebugSubUpdate<T>::value)
    }
}
