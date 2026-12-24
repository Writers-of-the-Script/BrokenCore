package net.thebrokenscript.brokencore.impl.handlers

import net.minecraft.server.level.ServerPlayer
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.impl.config.BCConfigs

object ServerChatHandler {
    fun handle(sender: ServerPlayer, message: String) {
        if (!BCConfigs.server.chat.enableChatResponses) return
        val data = sender.level().registryAccess().registryOrThrow(BCRegistries.DATA_CHAT_RESPONSE_KEY)
        for ((_, response) in data.entrySet()) {
            if (response.check(message) && response.shouldExecute(sender.serverLevel(), sender)) {
                response.run(sender.serverLevel(), sender)
                return
            }
        }
        for ((_, response) in BCRegistries.CHAT_RESPONSE.entrySet()) {
            if (response.check(message) && response.shouldExecute(sender.serverLevel(), sender)) {
                //if (!BCConfigs.server.chat.enabledChatResponses.contains(key.location())) break
                response.execute(sender.serverLevel(), sender)
                break
            }
        }
    }
}