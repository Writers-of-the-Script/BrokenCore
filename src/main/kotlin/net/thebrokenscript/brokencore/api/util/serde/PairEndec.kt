package net.thebrokenscript.brokencore.api.util.serde

import io.wispforest.endec.Deserializer
import io.wispforest.endec.Endec
import io.wispforest.endec.SerializationContext
import io.wispforest.endec.Serializer

class PairEndec<L, R>(private val left: Endec<L>, private val right: Endec<R>) : Endec<Pair<L, R>> {
    override fun encode(
        ctx: SerializationContext, serializer: Serializer<*>, value: Pair<L, R>
    ) {
        left.encode(ctx, serializer, value.first)
        right.encode(ctx, serializer, value.second)
    }

    override fun decode(
        ctx: SerializationContext, deserializer: Deserializer<*>
    ): Pair<L, R> = left.decode(ctx, deserializer) to right.decode(ctx, deserializer)
}