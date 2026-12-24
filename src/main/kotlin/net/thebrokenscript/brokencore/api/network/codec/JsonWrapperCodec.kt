package net.thebrokenscript.brokencore.api.network.codec

import com.google.gson.JsonObject
import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.DynamicOps

class JsonWrapperCodec<V>(
    private val toJson: (V) -> JsonObject,
    private val fromJson: (JsonObject) -> V
) : Codec<V> {
    override fun <T : Any> encode(
        input: V,
        ops: DynamicOps<T>,
        prefix: T
    ) = JsonCodec.encode(toJson(input), ops, prefix)

    override fun <T : Any> decode(
        ops: DynamicOps<T>,
        input: T
    ): DataResult<Pair<V, T>> {
        val fromJson = fromJson(JsonCodec.decode(ops, input).orThrow.first)
        return DataResult.success(Pair(fromJson, input))
    }
}