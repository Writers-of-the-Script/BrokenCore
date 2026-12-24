package net.thebrokenscript.brokencore.api.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec

/**
 * A type of packet that uses a stream codec for serializing and deserializing.
 */
abstract class StreamCodecPacket<P : StreamCodecPacket<P, T>, T>(
    private val codec: StreamCodec<in RegistryFriendlyByteBuf, T>
) : BaseDataPacket<P, T>() {
    override fun write(buf: RegistryFriendlyByteBuf, packet: P) {
        if (packet.data == null) {
            buf.writeBoolean(false)
        } else {
            buf.writeBoolean(true)
            codec.encode(buf, packet.data!!)
        }
    }

    override fun read(buf: RegistryFriendlyByteBuf): P = factory().apply {
        data = if (buf.readBoolean()) codec.decode(buf) else null
    }
}
