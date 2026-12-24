package net.thebrokenscript.brokencore.api.platform

import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.api.network.BasePacket
import java.util.*

interface PlatformNetworking {
    fun sendToAllPlayers(packet: CustomPacketPayload, vararg packets: CustomPacketPayload)
    fun sendToPlayer(player: ServerPlayer, packet: CustomPacketPayload, vararg packets: CustomPacketPayload)
    fun sendToPlayersInLevel(level: ServerLevel, packet: CustomPacketPayload, vararg packets: CustomPacketPayload)
    fun sendToPlayersTrackingEntityAndSelf(entity: Entity, packet: CustomPacketPayload, vararg packets: CustomPacketPayload)
    fun sendToPlayersTrackingEntity(entity: Entity, packet: CustomPacketPayload, vararg packets: CustomPacketPayload)

    fun sendToServer(packet: CustomPacketPayload)

    fun <P : BasePacket<P>> registerPacket(packet: P): P

    fun isClient(): Boolean

    companion object {
        val INSTANCE: PlatformNetworking = ServiceLoader.load(PlatformNetworking::class.java).first()
    }
}