package net.thebrokenscript.brokencore.api.registry.builders

import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.responses.ChatResponseAction

/**
 * A simple builder for a [ChatResponseAction].
 */
@RegistryDslMarker
class ChatResponseActionBuilder(
    parent: BrokenReg, name: String, val doc: String,
    private val func: ServerPlayer.(JsonObject) -> Unit
) :
    SimpleBuilder<ChatResponseActionBuilder, ChatResponseAction>(
        parent, BCRegistries.CHAT_RESPONSE_ACTION_KEY, name
    ) {
    override fun createObject(): ChatResponseAction = ChatResponseAction(
        ResourceLocation.fromNamespaceAndPath(parent.modId, name), doc, func
    )
}
