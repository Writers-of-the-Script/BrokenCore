package net.thebrokenscript.brokencore.api.commands

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.SharedSuggestionProvider
import net.thebrokenscript.brokencore.api.dsl.isSurrounded
import net.thebrokenscript.brokencore.api.dsl.void

class CommandNode<S : SharedSuggestionProvider>(
    private val dispatcher: CommandDispatcher<S>,
    private var parent: CommandArg<S>? = null,
    private val isRoot: Boolean = false,
    private val permissionLevel: Int? = null
) {
    internal var roots = mutableListOf<LiteralArgumentBuilder<S>>()

    @Suppress("UNCHECKED_CAST")
    private fun buildCommand(
        cmd: String, vararg argTypes: ArgumentType<*>, executes: ((CommandContext<S>) -> Int)? = null
    ): Pair<LiteralArgumentBuilder<S>, CommandArg<S>> {
        // This function is entirely esoteric and I find that funny :P

        val bits = cmd.removePrefix("/").split(" ").toMutableList()
        val parts = mutableListOf<CommandPart>()

        for (bit in bits) {
            parts += when (bit.isSurrounded("[", "]")) {
                true -> CommandPart(PartType.ARGUMENT, bit.removeSurrounding("[", "]"))
                else -> CommandPart(PartType.LITERAL, bit)
            }
        }

        check(parts.isNotEmpty()) { "Commands must not be empty!" }

        val argNames = parts.filter { it.type == PartType.ARGUMENT }.map { it.name }

        check(argNames.size == argTypes.size) { "There must be one argument type for every argument!" }

        val argsMap = argNames.zip(argTypes).toMap()

        for (part in parts) {
            if (part.type == PartType.ARGUMENT) part.argument = argsMap[part.name]
        }

        val componentMap: MutableList<Pair<String, CommandArg<S>>> = parts.map {
            val arg = it.argument as? SuggestingArgument<S, Any, *>

            val out = when {
                it.type == PartType.LITERAL -> CommandUtil.literal(it.name)
                arg != null -> CommandUtil.argument<S, Any>(it.name, arg.arg).suggests(arg.suggester)
                else -> CommandUtil.argument(it.name, it.argument as ArgumentType<*>)
            }

            it.name to (if (permissionLevel != null) out.requires { s -> s.hasPermission(permissionLevel) } else out)
        }.toMutableList()

        val first = componentMap.removeFirst()
        val tree = mutableListOf(first.second.executes(executes))

        if (!componentMap.isEmpty()) {
            val last = componentMap.removeLast()

            tree += componentMap.map { it.second }
            tree += last.second.apply { executes?.let { this.executes(executes) } }
        }

        // a b c [d] [e]
        // [e] -> [d] - [d].then([e])
        // [d] -> c - c.then([d])
        // c -> b - b.then(c)
        // b -> a - a.then(b)
        // a = root
        // [e] = end

        // This used to be a loop but this is nicer :P

        // This should be done before anything, since .reversed() would not take it into account otherwise.
        val end = tree.removeLast()

        return tree.reversed().fold(end) { cur, it -> it.then(cur) } as LiteralArgumentBuilder<S> to end
    }

    fun add(cmd: String, vararg argTypes: ArgumentType<*>, executes: (CommandContext<S>) -> Int) =
        roots.add(buildCommand(cmd, *argTypes) { executes(it) }.first).void()

    fun child(cmd: String, permissionLevel: Int? = null, vararg argTypes: ArgumentType<*>) = CommandNode(
        dispatcher,
        buildCommand(cmd, *argTypes).also { roots.add(it.first) }.second,
        false,
        permissionLevel ?: this.permissionLevel
    )

    fun finish() = when {
        isRoot -> roots.forEach { dispatcher.register(it) }
        else -> roots.forEach { parent?.then(it) }
    }

    companion object {
        fun <S : SharedSuggestionProvider> create(dispatcher: CommandDispatcher<S>, permissionLevel: Int? = null) =
            CommandNode(dispatcher, null, true, permissionLevel)
    }
}
