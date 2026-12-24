package net.thebrokenscript.brokencore.impl.registry

import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.chat
import net.thebrokenscript.brokencore.api.dsl.miximpl.queue
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.responses.DataChatResponse
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object BCChatResponseConditions {
    @JvmSynthetic internal val locations = mutableListOf<ResourceLocation>()
    init {
        BCReg.chatResponseCondition("in_dimension", "Params: ('dimension' ResourceLocation), ('not' Boolean(false))") {
            val name = it["dimension"].asString
            val invert = if (it.has("not")) it["not"].asInt == 1 else false
            (level().dimension().location() == ResourceLocation.tryParse(name)) == invert
        }

        BCReg.chatResponseCondition("last_response", "Params: ('is', ResourceLocation)") {
            val name = it["is"].asString
            val loc = ResourceLocation.tryParse(name) ?: return@chatResponseCondition false
            val msg = serverLevel().registryAccess().registry(BCRegistries.DATA_CHAT_RESPONSE_KEY).get()[loc]
            msg === DataChatResponse.last
        }

    }
}