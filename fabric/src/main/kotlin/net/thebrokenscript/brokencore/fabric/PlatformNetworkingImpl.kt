package net.thebrokenscript.brokencore.fabric

import net.fabricmc.api.EnvType
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.PlayerLookup
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBundlePacket
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.network.BasePacket
import net.thebrokenscript.brokencore.api.network.PacketDirection
import net.thebrokenscript.brokencore.api.network.PacketHandlerContext
import net.thebrokenscript.brokencore.api.platform.PlatformNetworking

class PlatformNetworkingImpl : PlatformNetworking {

    private fun clientbound(
        packet: CustomPacketPayload, rest: Array<out CustomPacketPayload>
    ): Packet<in ClientGamePacketListener> = if (rest.isEmpty()) ServerPlayNetworking.createS2CPacket(packet)
    else ClientboundBundlePacket(
        listOf(packet, *rest).map { ServerPlayNetworking.createS2CPacket(it) })

    override fun sendToAllPlayers(packet: CustomPacketPayload, vararg packets: CustomPacketPayload) {
        val pkt = clientbound(packet, packets)
        val srv = checkNotNull(server) { "sendToAllPlayers called before the server started" }
        PlayerLookup.all(srv).forEach { it.connection.send(pkt) }
    }

    override fun sendToPlayer(player: ServerPlayer, packet: CustomPacketPayload, vararg packets: CustomPacketPayload) =
        player.connection.send(clientbound(packet, packets))

    override fun sendToPlayersInLevel(
        level: ServerLevel, packet: CustomPacketPayload, vararg packets: CustomPacketPayload
    ) {
        val pkt = clientbound(packet, packets)
        PlayerLookup.world(level).forEach { it.connection.send(pkt) }
    }

    override fun sendToPlayersTrackingEntityAndSelf(
        entity: Entity, packet: CustomPacketPayload, vararg packets: CustomPacketPayload
    ) {
        if (entity is ServerPlayer) sendToPlayer(entity, packet, *packets)

        for (player in PlayerLookup.tracking(entity)) {
            sendToPlayer(player, packet, *packets)
        }
    }

    override fun sendToPlayersTrackingEntity(
        entity: Entity, packet: CustomPacketPayload, vararg packets: CustomPacketPayload
    ) {
        for (player in PlayerLookup.tracking(entity)) {
            sendToPlayer(player, packet, *packets)
        }
    }

    override fun sendToServer(packet: CustomPacketPayload) = FabricClientNetworking.send(packet)

    override fun isClient(): Boolean = FabricLoader.getInstance().environmentType == EnvType.CLIENT

    override fun <P : BasePacket<P>> registerPacket(packet: P): P {
        PayloadTypeRegistry.playC2S().register(packet.type(), packet.streamCodec())
        PayloadTypeRegistry.playS2C().register(packet.type(), packet.streamCodec())

        ServerPlayNetworking.registerGlobalReceiver(packet.type()) { payload, cx ->
            packet.handle(payload, wrapContext(cx))
        }

        if (isClient()) onClient { FabricClientNetworking.registerReceiver(packet) }

        return packet
    }

    private fun wrapContext(cx: ServerPlayNetworking.Context) = PacketHandlerContext(
        cx.player(),
        PacketDirection.SERVERBOUND,
        { it.run() },
        null,
        cx.player().connection,
    )

    companion object {
        internal var server: MinecraftServer? = null

        private val pendingClient = mutableListOf<() -> Unit>()
        private var clientReady = false

        private fun onClient(action: () -> Unit) = synchronized(pendingClient) {
            if (clientReady) action() else pendingClient += action
        }

        internal fun init() = Unit

        internal fun initClient() = synchronized(pendingClient) {
            clientReady = true
            pendingClient.forEach { it() }
            pendingClient.clear()
        }
    }
}