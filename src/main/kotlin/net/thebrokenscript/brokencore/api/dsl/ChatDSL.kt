@file:JvmName("ChatUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.network.chat.*
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.LevelAccessor

/**
 * Send a message to all players through chat.
 */
fun LevelAccessor.chat(component: Component, bypassHiddenChat: Boolean = false) =
    server?.playerList?.broadcastSystemMessage(component, bypassHiddenChat)

/**
 * Send a chat message to all players as this player.
 */
fun ServerPlayer.say(msg: Component) {
    server.playerList.broadcastAll(
        ClientboundPlayerChatPacket(
            uuid, 0, null, SignedMessageBody.unsigned("").pack(
                MessageSignatureCache.createDefault()
            ), msg, FilterMask.PASS_THROUGH, ChatType.bind(ChatType.CHAT, this)
        )
    )
}
