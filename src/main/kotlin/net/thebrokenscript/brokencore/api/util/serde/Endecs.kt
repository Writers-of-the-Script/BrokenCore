package net.thebrokenscript.brokencore.api.util.serde

import io.wispforest.endec.Endec
import io.wispforest.owo.serialization.CodecUtils
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey

object Endecs {
    fun <L, R> pair(left: Endec<L>, right: Endec<R>) = PairEndec(left, right)

    fun <T> resourceKey(registryKey: ResourceKey<Registry<T>>): Endec<ResourceKey<T>> =
        CodecUtils.toEndec(ResourceKey.codec(registryKey), ResourceKey.streamCodec(registryKey))
}