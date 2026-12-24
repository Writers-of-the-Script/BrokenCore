package net.thebrokenscript.brokencore.api.network

import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ServerGamePacketListener
import net.minecraft.world.entity.player.Player

class PacketHandlerContext(
    val player: Player?,
    val direction: PacketDirection,
    val enqueueWork: (Runnable) -> Unit,
    val clientListener: ClientGamePacketListener?,
    val serverListener: ServerGamePacketListener?,
) {
    @JvmField
    val isClientbound = direction == PacketDirection.CLIENTBOUND

    @JvmField
    val isServerbound = direction == PacketDirection.SERVERBOUND
}
