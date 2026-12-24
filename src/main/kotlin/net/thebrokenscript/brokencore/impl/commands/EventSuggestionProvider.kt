package net.thebrokenscript.brokencore.impl.commands

import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.SuggestionProvider
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import java.util.concurrent.CompletableFuture

class EventSuggestionProvider : SuggestionProvider<CommandSourceStack> {
    override fun getSuggestions(
        context: CommandContext<CommandSourceStack>, builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> {
        BCRegistries.EVENT.keySet().map(ResourceLocation::toString)
            .filter { it.startsWith(builder.remaining, true) }.forEach(builder::suggest)

        return builder.buildFuture()
    }
}
