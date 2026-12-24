package net.thebrokenscript.brokencore.api.network

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation

abstract class BasePacket<P : BasePacket<P>> : CustomPacketPayload {
    abstract val id: ResourceLocation

    protected val packetType get() = CustomPacketPayload.Type<P>(id)

    override fun type(): CustomPacketPayload.Type<P> = packetType

    open fun factory(): P {
        @Suppress("UNCHECKED_CAST")
        val clazz = javaClass as Class<P>

        if (!clazz.constructors.any { it.parameters.isEmpty() }) throw IllegalArgumentException("Could not find zero-argument constructor for packet class ${clazz.simpleName}!")

        return clazz.getConstructor().newInstance() as P
    }

    @Suppress("UNCHECKED_CAST")
    fun writeSelf(buf: RegistryFriendlyByteBuf) = write(buf, this as P)

    @Suppress("UNCHECKED_CAST")
    fun handleSelf(cx: PacketHandlerContext) = handle(this as P, cx)

    abstract fun write(buf: RegistryFriendlyByteBuf, packet: P)
    abstract fun read(buf: RegistryFriendlyByteBuf): P

    fun readAny(buf: RegistryFriendlyByteBuf): BasePacket<*> = read(buf)

    abstract fun handle(packet: P, cx: PacketHandlerContext)

    open fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, P> = StreamCodec.of(this::write, this::read)
}
