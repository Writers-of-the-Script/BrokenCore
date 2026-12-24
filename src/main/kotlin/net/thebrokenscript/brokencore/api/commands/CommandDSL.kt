package net.thebrokenscript.brokencore.api.commands

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.SharedSuggestionProvider
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.util.InstanceConsumer

class CommandDSL<S : SharedSuggestionProvider> private constructor(private val node: CommandNode<S>) {
    private var beforeAll = mutableListOf<(CommandContext<S>) -> Int?>()

    @JvmOverloads
    constructor(
        dispatcher: CommandDispatcher<S>, permissionLevel: Int? = null, block: InstanceConsumer<CommandDSL<S>>
    ) : this(CommandNode.create<S>(dispatcher, permissionLevel)) {
        gluedApply(block)
        finish()
    }

    fun beforeAll(func: (CommandContext<S>) -> Int?) = apply { beforeAll.add(func) }

    @JvmOverloads
    fun group(
        template: String,
        permissionLevel: Int? = null,
        vararg argTypes: ArgumentType<*>,
        block: InstanceConsumer<CommandDSL<S>>
    ): CommandDSL<S> = apply {
        CommandDSL(node.child(template, permissionLevel, *argTypes)).also { it.beforeAll.addAll(beforeAll) }
            .gluedApply(block).finish()
    }

    fun group(
        template: String, block: InstanceConsumer<CommandDSL<S>>
    ): CommandDSL<S> = apply {
        CommandDSL(node.child(template)).also { it.beforeAll.addAll(beforeAll) }.gluedApply(block).finish()
    }

    fun add(
        template: String, vararg types: ArgumentType<*>, execute: (CommandContext<S>) -> Int
    ): CommandDSL<S> = apply {
        node.add(template, *types) {
            for (func in beforeAll) func.invoke(it)?.let { res -> return@add res }

            execute(it)
        }
    }

    fun add(
        template: String, execute: (CommandContext<S>) -> Int
    ): CommandDSL<S> = apply {
        node.add(template) {
            for (func in beforeAll) func.invoke(it)?.let { res -> return@add res }

            execute(it)
        }
    }


    fun finish() = node.finish()
}
