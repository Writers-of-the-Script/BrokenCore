package net.thebrokenscript.brokencore.impl.resources

import com.google.common.collect.ImmutableMap
import com.google.gson.Gson
import com.google.gson.JsonParser
import io.netty.buffer.Unpooled
import kotlinx.serialization.json.Json
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.responses.DataChatResponse
import net.thebrokenscript.brokencore.api.xcsf.XcsfLoader
import net.thebrokenscript.brokencore.api.xcsf.XcsfStructure
import net.thebrokenscript.brokencore.impl.BrokenCore

object ReloadListener : ResourceManagerReloadListener {
    var xcsfStructures: ImmutableMap<ResourceLocation, XcsfStructure> = ImmutableMap.of()
        private set

    override fun onResourceManagerReload(resourceManager: ResourceManager) {
        reloadXcsf(resourceManager)
        reloadChatResponses(resourceManager)
    }

    /**
     * Gets a structure by its ResourceLocation id
     */
    fun getStructure(id: ResourceLocation): XcsfStructure? {
        return xcsfStructures[id]
    }

    private fun reloadChatResponses(manager: ResourceManager) {
        val found = manager.listResources("chat_response") { it.path.endsWith(".json") }.map {
            Pair(
                it.key.withPath(
                    it.key.path.replace(".json", "").removePrefix(
                        "chat_response/"
                    )
                ), it.value
            )
        }
        //DataChatResponse(JsonParser.parseString(String(res.open().readAllBytes())).asJsonObject)
        for ((id, res) in found) {
        }


    }

    private fun reloadXcsf(manager: ResourceManager) {
        val found = manager.listResources("xcsf_structure") { it.path.endsWith(".xcsf") }.map {
            Pair(
                it.key.withPath(
                    it.key.path.replace(".xcsf", "").removePrefix(
                        "xcsf_structure/"
                    )
                ), it.value
            )
        }

        val builder = ImmutableMap.builder<ResourceLocation, XcsfStructure>()

        for ((id, res) in found) {
            val stream = res.open()
            val raw = stream.readAllBytes()

            val data = try {
                XcsfLoader.decode(Unpooled.wrappedBuffer(raw))
            } catch (_: Exception) {
                null
            }

            if (data == null) {
                BrokenCore.LOGGER.error("Failed to decode XCSF Structure $id!")
                stream.close()
                continue
            }

            BrokenCore.LOGGER.info("Registering XCSF Structure $id...")

            builder.put(id, data)
            stream.close()
        }

        xcsfStructures = builder.build()
    }
}
