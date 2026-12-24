package net.thebrokenscript.brokencore.api.event.game

import com.mojang.brigadier.CommandDispatcher
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.thebrokenscript.brokencore.api.event.GameEvent

object RegistryEvents {
    @JvmField
    val REGISTER_COMMANDS = GameEvent<RegisterCommands>()

    open class RegisterCommands(
        val dispatcher: CommandDispatcher<CommandSourceStack>,
        val commandSelection: Commands.CommandSelection,
        val buildContext: CommandBuildContext
    )
}