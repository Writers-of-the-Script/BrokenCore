@file:JvmName("PacketUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.phys.Vec3

fun LevelAccessor.tryBroadcastPacket(packet: Packet<*>) = server?.playerList?.broadcastAll(packet)

fun LevelAccessor.tryBroadcastPacket(packet: CustomPacketPayload) {
    server?.playerList?.players?.forEach {
        it.sendPacket(packet)
    }
}

fun ServerLevel.broadcastPacketInLevel(packet: Packet<*>) = players().forEach { it.connection.send(packet) }

fun ServerLevel.broadcastPacketInLevel(packet: CustomPacketPayload) {
    players().forEach {
        it.sendPacket(packet)
    }
}

fun LevelAccessor.tryBroadcastPacketInRange(pos: Vec3, range: Number, packet: Packet<*>) =
    (this as? ServerLevel)?.findPlayersInRange(pos, range)?.forEach { it.connection.send(packet) }
