package net.thebrokenscript.brokencore.api.network

import net.minecraft.network.RegistryFriendlyByteBuf

abstract class ActionPacket<P : ActionPacket<P>> : BasePacket<P>() {
    fun create() = factory()

    override fun write(buf: RegistryFriendlyByteBuf, packet: P) {}
    override fun read(buf: RegistryFriendlyByteBuf): P = factory()
    override fun handle(packet: P, cx: PacketHandlerContext) = handle(cx)

    abstract fun handle(cx: PacketHandlerContext)
}