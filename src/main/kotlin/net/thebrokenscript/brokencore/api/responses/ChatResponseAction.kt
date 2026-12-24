package net.thebrokenscript.brokencore.api.responses

import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer

class ChatResponseAction internal constructor(
    val location: ResourceLocation,
    val doc: String,
    private val func: ServerPlayer.(params: JsonObject) -> Unit
)  {
    @JvmSynthetic internal fun execute(sender: ServerPlayer, params: JsonObject) = func(sender, params)
}