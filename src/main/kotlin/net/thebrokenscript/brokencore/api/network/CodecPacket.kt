package net.thebrokenscript.brokencore.api.network

import com.mojang.serialization.Codec
import net.minecraft.network.RegistryFriendlyByteBuf
import net.thebrokenscript.brokencore.api.dsl.decodeNbtOrThrow
import net.thebrokenscript.brokencore.api.dsl.encodeNbtOrThrow

/**
 * A type of packet that uses a codec for serializing and deserializing.
 */
abstract class CodecPacket<P : CodecPacket<P, T>, T>(
    private val codec: Codec<T>
) : BaseDataPacket<P, T>() {
    override fun write(buf: RegistryFriendlyByteBuf, packet: P) {
        if (packet.data == null) {
            buf.writeBoolean(false)
        } else {
            buf.writeBoolean(true)
            buf.writeNbt(codec.encodeNbtOrThrow(packet.data!!))
        }
    }

    override fun read(buf: RegistryFriendlyByteBuf): P = factory().apply {
        data = if (buf.readBoolean()) codec.decodeNbtOrThrow(buf.readNbt()!!) else null
    }
}
