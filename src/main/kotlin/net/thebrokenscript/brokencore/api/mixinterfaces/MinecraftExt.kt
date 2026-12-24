package net.thebrokenscript.brokencore.api.mixinterfaces

import net.minecraft.client.main.GameConfig

@Suppress("FunctionName")
interface MinecraftExt {
    fun `bc$getGameConfig`(): GameConfig
}