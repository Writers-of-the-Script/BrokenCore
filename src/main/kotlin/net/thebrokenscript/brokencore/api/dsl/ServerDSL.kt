@file:JvmName("ServerUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.network.chat.Component
import net.minecraft.server.MinecraftServer
import net.thebrokenscript.brokencore.api.animation.PlayerAnimationAPI
import java.util.*

fun MinecraftServer.chat(msg: String, bypassHiddenChat: Boolean = false) =
    playerList.broadcastSystemMessage(msg.c, bypassHiddenChat)

fun MinecraftServer.chat(msg: Component, bypassHiddenChat: Boolean = false) =
    playerList.broadcastSystemMessage(msg, bypassHiddenChat)

/**
 * Mainly for stopping looping player animations, but can be used to stop player animations early
 */
fun MinecraftServer.stopAnimatingPlayer(uuid: UUID) = PlayerAnimationAPI.stopAnimatingPlayer(uuid, this)