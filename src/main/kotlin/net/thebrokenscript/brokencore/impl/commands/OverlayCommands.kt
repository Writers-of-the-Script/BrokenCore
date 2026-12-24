package net.thebrokenscript.brokencore.impl.commands

import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.ResourceLocationArgument
import net.minecraft.commands.arguments.TimeArgument
import net.thebrokenscript.brokencore.api.commands.CommandDSL
import net.thebrokenscript.brokencore.api.dsl.*
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.registry.BCSounds

object OverlayCommands {
    fun CommandDSL<CommandSourceStack>.addOverlayCommands() {
        group("overlay") {
            add("clear [players]", EntityArgument.players()) {
                val players = EntityArgument.getPlayers(it, "players")

                for (player in players) player.tryClearOverlays()

                it.success("Cleared all overlays!")

                0
            }

            add(
                "show [players] [texture] [duration]",
                EntityArgument.players(),
                ResourceLocationArgument.id(),
                TimeArgument.time(1)
            ) {
                val players = EntityArgument.getPlayers(it, "players")
                val texture = ResourceLocationArgument.getId(it, "texture")
                val duration = it.getArgument("duration", Int::class.java).toLong()

                for (player in players) {
                    player.trySendOverlay(texture, duration)
                }

                it.success("Showing overlay ".c + texture.aqua + " to ".c + players.size.blue + " players for ".c + duration.lightPurple + " ticks...".c)

                0
            }

            add(
                "funny [players]", EntityArgument.players()
            ) {
                for (player in EntityArgument.getPlayers(it, "players")) {
                    player.sendSound(BCSounds.VINE_BOOM)
                    player.trySendOverlay(BrokenCore.id("textures/screens/flipper.png"), 15)
                }

                it.success("Performed funny :3")

                0
            }

            add(
                "silly [players]", EntityArgument.players()
            ) {
                for (player in EntityArgument.getPlayers(it, "players")) {
                    player.trySendOverlay(BrokenCore.id("textures/animated/integatlas.png"), 15)
                }

                it.success("Performed silly :3")

                0
            }
        }
    }
}
