package net.thebrokenscript.brokencore.api.network

import net.thebrokenscript.brokencore.api.platform.PlatformNetworking

open class PacketInitializer {
    protected fun <P : BasePacket<P>> register(packet: P): P {
        PacketRegistry.register(packet)
        return PlatformNetworking.INSTANCE.registerPacket(packet)
    }
}