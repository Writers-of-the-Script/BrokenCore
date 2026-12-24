package net.thebrokenscript.brokencore.api.registry.builders

import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.responses.ChatResponse

/**
 * A simple builder for a [ChatResponse].
 */
@RegistryDslMarker
class ChatResponseBuilder<T : ChatResponse>(parent: BrokenReg, name: String, ctor: () -> T) :
    SimpleLocalizedBuilder<ChatResponseBuilder<T>, ChatResponse, T>(
        parent, BCRegistries.CHAT_RESPONSE_KEY, name, ctor, Localizers.CHAT_RESPONSE
    )
