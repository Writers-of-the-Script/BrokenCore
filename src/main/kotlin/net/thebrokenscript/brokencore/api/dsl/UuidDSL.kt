@file:JvmName("UuidUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.server.MinecraftServer
import net.thebrokenscript.brokencore.api.animation.PlayerAnimationAPI
import java.util.*

/**
 * Mainly for stopping looping player animations, but can be used to stop player animations early
 */
fun UUID.stopAnimatingPlayer(server: MinecraftServer) = PlayerAnimationAPI.stopAnimatingPlayer(this, server)