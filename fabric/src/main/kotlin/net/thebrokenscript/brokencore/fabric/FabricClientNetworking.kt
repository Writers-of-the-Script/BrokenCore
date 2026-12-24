package net.thebrokenscript.brokencore.fabric

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.thebrokenscript.brokencore.api.network.BasePacket
import net.thebrokenscript.brokencore.api.network.PacketDirection
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext

internal object FabricClientNetworking {
    fun send(packet: CustomPacketPayload) = ClientPlayNetworking.send(packet)

    fun <P : BasePacket<P>> registerReceiver(packet: P) {
        ClientPlayNetworking.registerGlobalReceiver(packet.type()) { payload, cx ->
            packet.handle(
                payload, PacketHandlerContext(
                    cx.player(),
                    PacketDirection.CLIENTBOUND,
                    { it.run() },
                    cx.player().connection,
                    null,
                )
            )
        }
    }
}