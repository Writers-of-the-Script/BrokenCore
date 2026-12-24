package net.thebrokenscript.brokencore.impl.packets

import io.netty.buffer.Unpooled
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.config.ConfigContainer
import net.thebrokenscript.brokencore.api.network.BaseDataPacket
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext

class ConfigUpdatePacket : BaseDataPacket<ConfigUpdatePacket, RegistryFriendlyByteBuf>() {
    override val id: ResourceLocation = BCApi.id("config_update")

    override fun write(buf: RegistryFriendlyByteBuf, packet: ConfigUpdatePacket) {
        val sourceBuffer = packet.data ?: throw IllegalStateException("Cannot write null data")
        buf.writeVarInt(sourceBuffer.readableBytes())
        buf.writeBytes(sourceBuffer.slice())
    }

    override fun read(buf: RegistryFriendlyByteBuf): ConfigUpdatePacket = factory().apply {
        val length = buf.readVarInt()
        val bytes = ByteArray(length)
        buf.readBytes(bytes)
        data = RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), buf.registryAccess())
    }

    override fun handle(data: RegistryFriendlyByteBuf, cx: PacketHandlerContext) {
        if (cx.isClientbound) return
        if (cx.player?.hasPermissions(4) != true) return

        cx.enqueueWork {
            ConfigContainer.onUpdate(data)
        }
    }
}