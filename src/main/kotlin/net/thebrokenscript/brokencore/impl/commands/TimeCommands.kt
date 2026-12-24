package net.thebrokenscript.brokencore.impl.commands

import com.mojang.brigadier.arguments.IntegerArgumentType
import net.minecraft.commands.CommandSourceStack
import net.thebrokenscript.brokencore.api.commands.CommandDSL
import net.thebrokenscript.brokencore.api.commands.arguments.EnumArgument
import net.thebrokenscript.brokencore.api.network.PacketSender
import net.thebrokenscript.brokencore.api.world.TimeOfDay
import net.thebrokenscript.brokencore.impl.registry.BCPackets

object TimeCommands {
    fun CommandDSL<CommandSourceStack>.addTimeCommands() {
        group("time") {
            add("set [time]", EnumArgument.enumArgument(TimeOfDay::class.java)) {
                it.getArgument("time", TimeOfDay::class.java).set(it.source.level)
                0
            }

            add("fake [time]", EnumArgument.enumArgument(TimeOfDay::class.java)) {
                it.getArgument("time", TimeOfDay::class.java).setFake()
                0
            }

            add("fake off") {
                PacketSender.sendToAllPlayers(BCPackets.FAKE_TIME_OF_DAY.of(0, false))
                0
            }

            add("fake set [time]", IntegerArgumentType.integer(0, 24000)) {
                PacketSender.sendToAllPlayers(
                    BCPackets.FAKE_TIME_OF_DAY.of(
                        IntegerArgumentType.getInteger(
                            it, "time"
                        ), true
                    )
                )

                0
            }
        }
    }
}
