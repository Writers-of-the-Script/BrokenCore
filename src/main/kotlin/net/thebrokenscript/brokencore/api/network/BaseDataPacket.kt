package net.thebrokenscript.brokencore.api.network

abstract class BaseDataPacket<P : BaseDataPacket<P, T>, T> : BasePacket<P>() {
    protected var data: T? = null

    open fun of(dataIn: T) = factory().apply {
        data = dataIn
    }

    abstract fun handle(data: T, cx: PacketHandlerContext)

    override fun handle(packet: P, cx: PacketHandlerContext) {
        if (packet.data == null) {
            throw IllegalStateException("Packet data is null!")
        } else {
            handle(packet.data!!, cx)
        }
    }
}