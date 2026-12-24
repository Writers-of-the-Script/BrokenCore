package net.thebrokenscript.brokencore.impl.commands

import com.mojang.brigadier.arguments.StringArgumentType
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.thebrokenscript.brokencore.api.commands.CommandDSL
import net.thebrokenscript.brokencore.api.dsl.*
import net.thebrokenscript.brokencore.impl.registry.BCPackets

object PopupCommands {
    fun CommandDSL<CommandSourceStack>.addPopupCommands() {
        group("popup") {
            add(
                "show [players] [title] [message]",
                EntityArgument.players(),
                StringArgumentType.string(),
                StringArgumentType.greedyString()
            ) {
                val players = EntityArgument.getPlayers(it, "players")
                val title = StringArgumentType.getString(it, "title")
                val message = StringArgumentType.getString(it, "message")

                for (player in players) {
                    player.trySendCustomPacket(BCPackets.OPEN_ALERT_POPUP.of(title, message))
                }

                it.success("Sent popup to ".c + players.size.blue + " players.".c)

                0
            }
        }
    }
}
