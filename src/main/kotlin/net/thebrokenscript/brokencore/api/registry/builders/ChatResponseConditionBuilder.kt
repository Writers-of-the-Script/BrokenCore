package net.thebrokenscript.brokencore.api.registry.builders

import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.responses.ChatResponseCondition

/**
 * A simple builder for a [ChatResponseCondition].
 */
@RegistryDslMarker
class ChatResponseConditionBuilder(
    parent: BrokenReg, name: String, val doc: String,
    private val func: ServerPlayer.(JsonObject) -> Boolean
) :
    SimpleBuilder<ChatResponseConditionBuilder, ChatResponseCondition>(
        parent, BCRegistries.CHAT_RESPONSE_CONDITION_KEY, name
    ) {
    override fun createObject(): ChatResponseCondition = ChatResponseCondition(
        ResourceLocation.fromNamespaceAndPath(parent.modId, name), doc, func
    )
}
