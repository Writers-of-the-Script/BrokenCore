package net.thebrokenscript.brokencore.impl.client.commands

import net.minecraft.commands.SharedSuggestionProvider
import net.thebrokenscript.brokencore.api.commands.CommandDSL
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.aqua
import net.thebrokenscript.brokencore.api.dsl.c
import net.thebrokenscript.brokencore.api.dsl.chat
import net.thebrokenscript.brokencore.api.dsl.gold
import net.thebrokenscript.brokencore.api.dsl.green
import net.thebrokenscript.brokencore.api.dsl.plus
import net.thebrokenscript.brokencore.impl.client.BCClient

object ClientInspectCommands {
    fun <S : SharedSuggestionProvider> CommandDSL<S>.addClientInspectCommands() {
        group("inspect") {
            group("tasks") {
                add("client") {
                    MC.chat("${BCClient.queue.size} tasks queued (client)".gold)

                    for (task in BCClient.queue) {
                        MC.chat("${task.delay} ticks".aqua + " - ".c + task.javaClass.simpleName.green)
                    }

                    0
                }
            }
        }
    }
}