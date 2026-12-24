package net.thebrokenscript.brokencore.impl.debug.subscribers

import net.minecraft.SharedConstants
import net.minecraft.network.protocol.Packet
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.ServerPlayerDebugExt

class ServerDebugSubscribers(private val server: MinecraftServer) {
    private val enabledSubscriptions = mutableMapOf<DebugSubscription<*>, MutableList<ServerPlayer>>()

    private fun getSubscribersFor(subscription: DebugSubscription<*>): MutableList<ServerPlayer> {
        return enabledSubscriptions.getOrDefault(subscription, mutableListOf())
    }

    fun tick() {
        enabledSubscriptions.values.forEach { it.clear() }

        for (player in server.playerList.players) {
            for (subscription in (player as ServerPlayerDebugExt).`bc$debugSubscriptions`()) {
                enabledSubscriptions.computeIfAbsent(subscription) { mutableListOf() }.add(player)
            }
        }

        enabledSubscriptions.values.removeIf { it.isEmpty() }
    }

    fun broadcastToAll(subscription: DebugSubscription<*>, packet: Packet<*>) {
        for (player in getSubscribersFor(subscription)) {
            player.connection.send(packet)
        }
    }

    fun enabledSubscriptions(): Set<DebugSubscription<*>> = setOf(*enabledSubscriptions.keys.toTypedArray())
    fun hasAnySubscriberFor(subscription: DebugSubscription<*>) = getSubscribersFor(subscription).isNotEmpty()

    fun hasRequiredPermissions(player: ServerPlayer): Boolean {
        val profile = player.gameProfile

        return SharedConstants.IS_RUNNING_IN_IDE && server.isSingleplayerOwner(profile) || server.playerList.isOp(
            profile
        )
    }
}