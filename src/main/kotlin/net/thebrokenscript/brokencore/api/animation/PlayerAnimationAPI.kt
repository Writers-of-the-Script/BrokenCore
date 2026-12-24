package net.thebrokenscript.brokencore.api.animation

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.thebrokenscript.brokencore.api.network.PacketSender
import net.thebrokenscript.brokencore.impl.packets.AnimatePlayerEndecData
import net.thebrokenscript.brokencore.impl.packets.StopPlayerAnimEndecData
import net.thebrokenscript.brokencore.impl.registry.BCPackets
import java.util.*

object PlayerAnimationAPI {
    fun animatePlayer(player: ServerPlayer, layer: ResourceLocation, animation: String, loop: Boolean, syncCamera: Boolean, bodyVisible: Boolean) {
        PacketSender.sendToPlayersTrackingEntityAndSelf(player, BCPackets.ANIMATE_PLAYER.of(
            AnimatePlayerEndecData(
                modID = layer.namespace,
                layer = layer.path,
                playerUUID = player.uuid,
                animation = animation,
                loop = loop,
                syncCamera = syncCamera,
                bodyVisible = bodyVisible
            )
        ))
    }

    fun stopAnimatingPlayer(player: ServerPlayer) {
        PacketSender.sendToPlayersTrackingEntityAndSelf(
            player, BCPackets.STOP_PLAYER_ANIMATION.of(
                StopPlayerAnimEndecData(player.uuid)
            )
        )
    }

    fun stopAnimatingPlayer(uuid: UUID, server: MinecraftServer) {
        val player = server.playerList.players.find { it.uuid == uuid } ?: return
        stopAnimatingPlayer(player)
    }
}