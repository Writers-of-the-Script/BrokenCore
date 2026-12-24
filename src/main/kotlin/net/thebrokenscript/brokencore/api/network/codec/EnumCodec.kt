package net.thebrokenscript.brokencore.api.network.codec

import com.mojang.datafixers.util.Pair
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.DynamicOps
import java.util.EnumSet
import kotlin.reflect.KClass

class EnumCodec<E: Enum<E>>(clazz: KClass<E>) : Codec<E> {
    private val entries = EnumSet.allOf<E>(clazz.java).toList()
    override fun <T> encode(
        input: E,
        ops: DynamicOps<T>,
        prefix: T
    ): DataResult<T> = Codec.INT.encode(input.ordinal, ops, prefix)

    override fun <T> decode(
        ops: DynamicOps<T>,
        input: T
    ): DataResult<Pair<E, T>> {
        val decoded = Codec.INT.decode(ops, input)
        return if (decoded.isError)
            throw RuntimeException("Failed to decode enum ordinal")
        else DataResult.success(Pair(entries[decoded.orThrow.first], decoded.orThrow.second))
    }
}