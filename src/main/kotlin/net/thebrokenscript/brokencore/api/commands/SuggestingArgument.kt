package net.thebrokenscript.brokencore.api.commands

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.suggestion.SuggestionProvider
import net.minecraft.commands.SharedSuggestionProvider

class SuggestingArgument<S : SharedSuggestionProvider, V, T : ArgumentType<V>>(
    val arg: T, val suggester: SuggestionProvider<S>
) : ArgumentType<V> {
    override fun parse(reader: StringReader): V = arg.parse(reader)
}
