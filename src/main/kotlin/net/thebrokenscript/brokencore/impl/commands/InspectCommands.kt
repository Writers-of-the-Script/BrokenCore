package net.thebrokenscript.brokencore.impl.commands

import net.minecraft.commands.CommandSourceStack
import net.thebrokenscript.brokencore.api.commands.CommandDSL
import net.thebrokenscript.brokencore.api.dsl.aqua
import net.thebrokenscript.brokencore.api.dsl.c
import net.thebrokenscript.brokencore.api.dsl.gold
import net.thebrokenscript.brokencore.api.dsl.green
import net.thebrokenscript.brokencore.api.dsl.plus
import net.thebrokenscript.brokencore.api.dsl.send
import net.thebrokenscript.brokencore.api.dsl.miximpl.queue

object InspectCommands {
    fun CommandDSL<CommandSourceStack>.addInspectCommands() {
        group("inspect") {
            group("tasks") {
                add("server") {
                    val queue = it.source.server.queue

                    it.send("${queue.size} tasks queued (server)".gold)

                    for (task in queue) {
                        it.send("${task.delay} ticks".aqua + " - ".c + task.javaClass.simpleName.green)
                    }

                    0
                }
            }
        }
    }
}
