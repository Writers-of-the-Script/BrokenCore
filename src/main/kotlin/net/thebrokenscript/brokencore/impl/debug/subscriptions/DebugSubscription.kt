package net.thebrokenscript.brokencore.impl.debug.subscriptions

import net.minecraft.Util
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.thebrokenscript.brokencore.impl.debug.DebugRegistries
import java.util.*

class DebugSubscription<T> @JvmOverloads constructor(
    val valueStreamCodec: StreamCodec<in RegistryFriendlyByteBuf, T>?, val expireAfterTicks: Int = 0
) {
    @Suppress("UNCHECKED_CAST")
    fun packUpdate(value: T?): DebugSubUpdate<T> = DebugSubUpdate(this, Optional.ofNullable(value) as Optional<T>)

    @Suppress("UNCHECKED_CAST")
    fun emptyUpdate(): DebugSubUpdate<T> = DebugSubUpdate(this, Optional.empty<T>() as Optional<T>)

    fun packEvent(value: T): DebugSubEvent<T> = DebugSubEvent(this, value)

    override fun toString(): String = Util.getRegisteredName(DebugRegistries.DEBUG_SUBSCRIPTION, this)
}