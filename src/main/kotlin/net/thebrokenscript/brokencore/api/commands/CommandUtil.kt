package net.thebrokenscript.brokencore.api.commands

import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder

object CommandUtil {
    fun <S> literal(name: String): LiteralArgumentBuilder<S> = LiteralArgumentBuilder.literal<S>(name)

    fun <S, T> argument(name: String, type: ArgumentType<T>): RequiredArgumentBuilder<S, T> =
        RequiredArgumentBuilder.argument<S, T>(name, type)
}