package net.thebrokenscript.brokencore.api.responses

import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer

class ChatResponseCondition internal constructor(
    val location: ResourceLocation,
    val doc: String,
    private val func: ServerPlayer.(params: JsonObject) -> Boolean
) {
    @JvmSynthetic internal fun check(sender: ServerPlayer, params: JsonObject) = func(sender, params)

}