package net.thebrokenscript.brokencore.api.entity.fake_player

import net.minecraft.network.Connection
import net.minecraft.network.PacketListener
import net.minecraft.network.protocol.PacketFlow

class FakeConnection : Connection(PacketFlow.SERVERBOUND) {
    override fun setListenerForServerboundHandshake(packetListener: PacketListener) {}
}
