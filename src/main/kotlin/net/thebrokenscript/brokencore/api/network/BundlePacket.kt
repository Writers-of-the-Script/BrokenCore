package net.thebrokenscript.brokencore.api.network

import io.netty.buffer.Unpooled
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi

class BundlePacket(val packets: List<BasePacket<*>> = emptyList()) : BasePacket<BundlePacket>() {
    init {
        require(packets.none { it is BundlePacket }) { "Nested bundles are not allowed" }
    }

    override val id: ResourceLocation = BCApi.id("bundle_packet")

    override fun write(buf: RegistryFriendlyByteBuf, packet: BundlePacket) {
        buf.writeVarInt(packet.packets.size)
        for (inner in packet.packets) {
            buf.writeResourceLocation(inner.id)
            val tmp = RegistryFriendlyByteBuf(Unpooled.buffer(), buf.registryAccess())
            try {
                inner.writeSelf(tmp)
                buf.writeVarInt(tmp.readableBytes())
                buf.writeBytes(tmp)
            } finally {
                tmp.release()
            }
        }
    }

    override fun read(buf: RegistryFriendlyByteBuf): BundlePacket {
        val count = buf.readVarInt()
        require(count in 0..MAX_BUNDLE_SIZE) { "Bundle too large: $count" }

        val out = ArrayList<BasePacket<*>>(count)
        repeat(count) {
            val innerId = buf.readResourceLocation()
            require(innerId != id) { "Nested bundles are not allowed" }

            val len = buf.readVarInt()
            require(len in 0..buf.readableBytes()) { "Bad inner packet length: $len" }
            val slice = RegistryFriendlyByteBuf(buf.readSlice(len), buf.registryAccess())
            val proto = PacketRegistry[innerId] ?: error("Unknown packet '$innerId' in bundle")
            out += proto.readAny(slice)
        }
        return BundlePacket(out)
    }

    override fun handle(packet: BundlePacket, cx: PacketHandlerContext) {
        packet.packets.forEach { it.handleSelf(cx) }
    }

    companion object {
        /**
         * The max size of the bundle
         */
        const val MAX_BUNDLE_SIZE = 256

        /**
         * Use this to create bundled packet with multiple packets in it. usage:
         * val bundle = [BundlePacket].of(ExamplePacketA, ExamplePacketB, ...)
         */
        fun of(vararg packets: BasePacket<*>) = BundlePacket(packets.toList())
    }
}