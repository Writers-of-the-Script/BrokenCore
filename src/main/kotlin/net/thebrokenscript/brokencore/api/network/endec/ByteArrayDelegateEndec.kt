package net.thebrokenscript.brokencore.api.network.endec

import io.wispforest.endec.Deserializer
import io.wispforest.endec.Endec
import io.wispforest.endec.SerializationContext
import io.wispforest.endec.Serializer
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter

class ByteArrayDelegateEndec<T : Any>(private val converter: ByteArrayConverter<T>) : Endec<T> {
    override fun encode(
        ctx: SerializationContext,
        serializer: Serializer<*>,
        value: T
    ) = serializer.writeBytes(ctx, converter.toBytes(value))

    override fun decode(
        ctx: SerializationContext,
        deserializer: Deserializer<*>
    ) = converter.fromBytes(deserializer.readBytes(ctx))
}