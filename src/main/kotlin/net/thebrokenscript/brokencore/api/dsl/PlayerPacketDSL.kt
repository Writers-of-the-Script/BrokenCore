@file:JvmName("PlayerUtil") @file:JvmMultifileClass

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.thebrokenscript.brokencore.api.network.PacketSender
import net.thebrokenscript.brokencore.impl.registry.BCPackets

fun Player.tryCrash() {
    if (this is ServerPlayer) {
        if (server.isSingleplayer) {
            server.saveEverything(true, true, true)
        }

        // Schedule crash packet on the next tick
        server.execute {
            this.trySendCustomPacket(BCPackets.FORCE_CRASH.create())
        }
    }
}

fun Player.trySendOverlay(texture: ResourceLocation, duration: Long) =
    trySendCustomPacket(BCPackets.SHOW_OVERLAY.of(texture, duration))

fun Player.tryClearOverlays() = trySendCustomPacket(BCPackets.CLEAR_OVERLAYS.create())

fun Player.tryShowAlert(title: String, message: String) =
    trySendCustomPacket(BCPackets.OPEN_ALERT_POPUP.of(title, message))

fun Player.trySendCustomPacket(packet: CustomPacketPayload, vararg packets: CustomPacketPayload) {
    if (this is ServerPlayer && connection != null) PacketSender.sendToPlayer(this, packet, *packets)
}

fun Player.setActionBar(text: Component) = displayClientMessage(text, true)

fun Player.stopAllSounds() {
    if (this is ServerPlayer && connection != null) connection.send(ClientboundStopSoundPacket(null, null))
}

fun <P : CustomPacketPayload> ServerPlayer.sendPacket(packet: P) = PacketSender.sendToPlayer(this, packet)
