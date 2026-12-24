@file:JvmName("CommandCxUtil")
@file:Suppress("unused")

package net.thebrokenscript.brokencore.api.dsl

import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.Component

fun String.fail(cx: CommandContext<CommandSourceStack>, styled: Boolean = true) =
    cx.source.sendFailure(if (styled) red else c)

fun Component.fail(cx: CommandContext<CommandSourceStack>, styled: Boolean = true) =
    cx.source.sendFailure(if (styled) red else this)

fun String.success(cx: CommandContext<CommandSourceStack>, styled: Boolean = true) =
    cx.source.sendSuccess(if (styled) green else c)

fun Component.success(cx: CommandContext<CommandSourceStack>, styled: Boolean = true) =
    cx.source.sendSuccess(if (styled) green else this)

fun CommandSourceStack.sendFailure(msg: Component, styled: Boolean = true) = sendFailure(if (styled) msg.red else msg)
fun CommandSourceStack.sendWarning(msg: Component, styled: Boolean = true) = send(if (styled) msg.yellow else msg)
fun CommandSourceStack.sendSuccess(msg: Component, styled: Boolean = true) =
    sendSuccess({ if (styled) msg.green else msg }, true)

fun CommandSourceStack.sendFailure(msg: String, styled: Boolean = true) = sendFailure(msg.c, styled)
fun CommandSourceStack.sendWarning(msg: String, styled: Boolean = true) = sendWarning(msg.c, styled)
fun CommandSourceStack.sendSuccess(msg: String, styled: Boolean = true) = sendSuccess(msg.c, styled)

fun CommandSourceStack.send(msg: Component) = sendSystemMessage(msg)
fun CommandSourceStack.send(msg: String) = send(msg.c)

fun CommandContext<CommandSourceStack>.fail(msg: Component, styled: Boolean = true) = source.sendFailure(msg, styled)
fun CommandContext<CommandSourceStack>.warn(msg: Component, styled: Boolean = true) = source.sendWarning(msg, styled)
fun CommandContext<CommandSourceStack>.success(msg: Component, styled: Boolean = true) = source.sendSuccess(msg, styled)

fun CommandContext<CommandSourceStack>.fail(msg: String, styled: Boolean = true) = source.sendFailure(msg, styled)
fun CommandContext<CommandSourceStack>.warn(msg: String, styled: Boolean = true) = source.sendWarning(msg, styled)
fun CommandContext<CommandSourceStack>.success(msg: String, styled: Boolean = true) = source.sendSuccess(msg, styled)

fun CommandContext<CommandSourceStack>.send(msg: Component) = source.send(msg)
fun CommandContext<CommandSourceStack>.send(msg: String) = source.send(msg)

