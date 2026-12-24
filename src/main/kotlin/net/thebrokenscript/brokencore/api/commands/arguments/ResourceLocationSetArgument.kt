package net.thebrokenscript.brokencore.api.commands.arguments

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.commands.synchronization.ArgumentTypeInfo
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.commands.ArgumentTypeRegistration
import java.util.concurrent.CompletableFuture

class ResourceLocationSetArgument(private val ids: () -> Collection<ResourceLocation>) :
    ArgumentType<ResourceLocation> {
    override fun parse(reader: StringReader): ResourceLocation {
        val value = ResourceLocation.read(reader)

        if (ids().contains(value)) {
            return value
        } else {
            throw INVALID_VALUE.createWithContext(
                reader, value, ids().joinToString(",") { it.toString() })
        }
    }

    override fun <S> listSuggestions(
        context: CommandContext<S>, builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> = SharedSuggestionProvider.suggest(
        ids().map { it.toString() }, builder
    )

    override fun getExamples() = ids().map { it.toString() }

    class Info : ArgumentTypeInfo<ResourceLocationSetArgument, Info.Template> {
        override fun serializeToNetwork(template: Template, buffer: FriendlyByteBuf) {
            val ids = template.ids()

            buffer.writeInt(ids.size)

            for (id in ids) {
                buffer.writeUtf(id.toString())
            }
        }

        @Suppress("WRONG_NULLABILITY_FOR_JAVA_OVERRIDE", "UNCHECKED_CAST", "WRONG_TYPE_FOR_JAVA_OVERRIDE")
        override fun deserializeFromNetwork(buffer: FriendlyByteBuf): Template? {
            try {
                val count = buffer.readInt()
                val all = mutableListOf<ResourceLocation>()

                repeat((0 until count).count()) {
                    all.add(ResourceLocation.parse(buffer.readUtf()))
                }

                return Template { all }
            } catch (_: ClassNotFoundException) {
                return null
            }
        }

        override fun serializeToJson(template: Template, json: JsonObject) =
            json.add("ids", JsonArray().apply { template.ids().forEach { add(it.toString()) } })

        override fun unpack(argument: ResourceLocationSetArgument) = Template(argument.ids)

        inner class Template internal constructor(val ids: () -> Collection<ResourceLocation>) :
            ArgumentTypeInfo.Template<ResourceLocationSetArgument> {
            override fun instantiate(cx: CommandBuildContext) = ResourceLocationSetArgument(ids)
            override fun type() = this@Info
        }
    }

    private class Registrar {
        fun register() = ArgumentTypeRegistration.registerByClass(
            ResourceLocationSetArgument::class.java, Info()
        )
    }

    companion object {
        val INVALID_VALUE: Dynamic2CommandExceptionType = Dynamic2CommandExceptionType { found, constants ->
            Component.literal("ResourceLocation must be one of $constants, found $found")
        }

        fun idSet(ids: () -> Collection<ResourceLocation>) = ResourceLocationSetArgument(ids)

        fun register() = Registrar().register()
    }
}