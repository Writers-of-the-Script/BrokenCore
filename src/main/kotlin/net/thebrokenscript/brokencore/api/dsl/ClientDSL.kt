@file:JvmName("ClientUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

@SideOnly(Side.CLIENT)
val MC: Minecraft get() = Minecraft.getInstance()

@SideOnly(Side.CLIENT) fun Minecraft.chat(msg: Component) = player?.send(msg)
@SideOnly(Side.CLIENT) fun Minecraft.chat(msg: String) = player?.send(msg)
