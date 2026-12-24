package net.thebrokenscript.brokencore.api.client.dsl

import com.mojang.brigadier.context.CommandContext
import net.minecraft.client.Minecraft
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.coordinates.Coordinates

fun CommandContext<*>.clientSourceStack(): CommandSourceStack {
    (source as? CommandSourceStack)?.let { return it }

    val player = Minecraft.getInstance().player
        ?: error("Client command executed without a player")

    return player.createCommandSourceStack()
}

fun CommandContext<*>.clientCoordinates(name: String): Coordinates =
    getArgument(name, Coordinates::class.java)