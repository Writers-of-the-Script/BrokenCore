package net.thebrokenscript.brokencore.api.commands.arguments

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
import net.thebrokenscript.brokencore.api.commands.ArgumentTypeRegistration
import java.util.concurrent.CompletableFuture

class EnumArgument<T : Enum<T>>(private val enumClass: Class<T>) : ArgumentType<T> {
    override fun parse(reader: StringReader): T {
        val name = reader.readUnquotedString()

        try {
            return java.lang.Enum.valueOf(enumClass, name) as T
        } catch (_: IllegalArgumentException) {
            throw INVALID_ENUM.createWithContext(
                reader, name, enumClass.getEnumConstants().map(Enum<T>::name).toTypedArray()
            )
        }
    }

    override fun <S> listSuggestions(
        context: CommandContext<S>, builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> = SharedSuggestionProvider.suggest(
        enumClass.getEnumConstants().map(Enum<T>::name), builder
    )

    override fun getExamples() = enumClass.getEnumConstants().map(Enum<T>::name).toMutableList()

    class Info<T : Enum<T>> : ArgumentTypeInfo<EnumArgument<T>, Info<T>.Template> {
        override fun serializeToNetwork(template: Template, buffer: FriendlyByteBuf) {
            buffer.writeUtf(template.enumClass.name)
        }

        @Suppress("WRONG_NULLABILITY_FOR_JAVA_OVERRIDE", "UNCHECKED_CAST", "WRONG_TYPE_FOR_JAVA_OVERRIDE")
        override fun deserializeFromNetwork(buffer: FriendlyByteBuf): Template? {
            try {
                val name = buffer.readUtf()

                return Template(Class.forName(name) as Class<T>)
            } catch (_: ClassNotFoundException) {
                return null
            }
        }

        override fun serializeToJson(template: Template, json: JsonObject) =
            json.addProperty("enum", template.enumClass.name)

        override fun unpack(argument: EnumArgument<T>) = Template(argument.enumClass)

        inner class Template internal constructor(val enumClass: Class<T>) :
            ArgumentTypeInfo.Template<EnumArgument<T>> {
            override fun instantiate(cx: CommandBuildContext) = EnumArgument(this.enumClass)
            override fun type() = this@Info
        }
    }

    private class Registrar<T : Enum<T>> {
        fun register() = ArgumentTypeRegistration.registerByClass<EnumArgument<T>, Info<T>.Template, Info<T>>(
            EnumArgument::class.java, Info()
        )
    }

    companion object {
        val INVALID_ENUM: Dynamic2CommandExceptionType = Dynamic2CommandExceptionType { found, constants ->
            Component.literal("Enum constant must be one of $constants, found $found")
        }

        fun <R : Enum<R>> enumArgument(enumClass: Class<R>) = EnumArgument(enumClass)

        fun register() = Registrar().register()
    }
}