package net.thebrokenscript.brokencore.impl.debug.subscriptions

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.thebrokenscript.brokencore.impl.debug.DebugRegistries

@JvmRecord
data class DebugSubEvent<T>(val subscription: DebugSubscription<T>, val value: T) {
    companion object {
        @JvmStatic
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, DebugSubEvent<*>> =
            ByteBufCodecs
                .registry(DebugRegistries.DEBUG_SUBSCRIPTION_KEY)
                .dispatch(DebugSubEvent<*>::subscription) { streamCodec(it) }

        @Suppress("UNCHECKED_CAST")
        private fun <T> streamCodec(sub: DebugSubscription<T>): StreamCodec<RegistryFriendlyByteBuf, DebugSubEvent<T>> =
            (sub.valueStreamCodec!! as StreamCodec<RegistryFriendlyByteBuf, T>).map(
                    { DebugSubEvent(sub, it) },
                    DebugSubEvent<T>::value
                )
    }
}
