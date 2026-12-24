package net.thebrokenscript.brokencore.api.network

import io.wispforest.endec.Endec
import io.wispforest.endec.format.bytebuf.ByteBufDeserializer
import io.wispforest.endec.format.bytebuf.ByteBufSerializer
import net.minecraft.network.RegistryFriendlyByteBuf

/**
 * A type of packet that uses Endecs for serialization.
 */
abstract class EndecPacket<P : EndecPacket<P, T>, T>(
    private val endec: Endec<T>
) : BaseDataPacket<P, T>() {
    override fun write(buf: RegistryFriendlyByteBuf, packet: P) {
        if (packet.data == null) {
            buf.writeBoolean(false)
        } else {
            buf.writeBoolean(true)
            endec.encodeFully({ ByteBufSerializer.of(buf) }, packet.data)
        }
    }

    override fun read(buf: RegistryFriendlyByteBuf): P = factory().apply {
        data = if (buf.readBoolean()) endec.decodeFully(ByteBufDeserializer::of, buf) else null
    }
}
