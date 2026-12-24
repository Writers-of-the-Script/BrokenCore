package net.thebrokenscript.brokencore.api.network

import com.mojang.logging.LogUtils
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.platform.PlatformNetworking

/**
 * Basically a wrapper for PacketDistributor because I want to support Fabric with this library
 * in the future.
 */
object PacketSender {
    private val LOGGER = LogUtils.getLogger()

    fun sendToAllPlayers(packet: CustomPacketPayload, vararg packets: CustomPacketPayload) =
        PlatformNetworking.INSTANCE.sendToAllPlayers(packet, *packets)

    fun sendToPlayer(player: ServerPlayer, packet: CustomPacketPayload, vararg packets: CustomPacketPayload) =
        PlatformNetworking.INSTANCE.sendToPlayer(player, packet, *packets)

    fun sendToPlayersInLevel(level: ServerLevel, packet: CustomPacketPayload, vararg packets: CustomPacketPayload) =
        PlatformNetworking.INSTANCE.sendToPlayersInLevel(level, packet, *packets)

    fun sendToPlayersTrackingEntityAndSelf(ent: Entity, packet: CustomPacketPayload, vararg packets: CustomPacketPayload) =
        PlatformNetworking.INSTANCE.sendToPlayersTrackingEntityAndSelf(ent, packet, *packets)

    fun sendToPlayersTrackingEntity(ent: Entity, packet: CustomPacketPayload, vararg packets: CustomPacketPayload) =
        PlatformNetworking.INSTANCE.sendToPlayersTrackingEntity(ent, packet, *packets)


    fun sendToServer(packet: BasePacket<*>, vararg packets: BasePacket<*>) {
        if (!ClientConnectionCheck.isConnected()) {
            LOGGER.debug("Dropped serverbound packet {}: no active connection", packet.id)
            return
        }

        val payload: CustomPacketPayload =
            if (packets.isEmpty()) packet
            else BundlePacket.of(packet, *packets)

        PlatformNetworking.INSTANCE.sendToServer(payload)
    }
}

internal object ClientConnectionCheck {
    fun isConnected(): Boolean = PlatformNetworking.INSTANCE.isClient() && ClientImpl.isConnected()

    private object ClientImpl {
        fun isConnected(): Boolean = MC.connection != null && MC.level != null
    }
}