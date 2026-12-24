package net.thebrokenscript.brokencore.api.client.overlay

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.thebrokenscript.brokencore.api.network.PacketSender
import net.thebrokenscript.brokencore.impl.registry.BCPackets

/**
 * A queue specifically for showing overlays to players.
 * This will gather all the overlays to show, then send a single packet to the client to queue them all at once.
 */
class OverlayQueue {
    private val infos = mutableListOf<OverlayQueueInfo>()
    private var currentDelay: Long = 0

    /**
     * Add an overlay to be shown.
     */
    fun add(delay: Long, texture: ResourceLocation, duration: Long) {
        currentDelay += delay
        infos.add(OverlayQueueInfo(texture, duration, currentDelay))
    }

    /**
     * Start the queue for the specified players.
     */
    fun send(vararg players: ServerPlayer) {
        for (player in players) {
            PacketSender.sendToPlayer(player, BCPackets.OVERLAY_QUEUE.of(infos))
        }
    }

    val totalTime: Long get() = currentDelay
}