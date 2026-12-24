package net.thebrokenscript.brokencore.fabric

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.thebrokenscript.brokencore.api.registry.handlers.ClientBlockHandler
import net.thebrokenscript.brokencore.impl.BrokenCore
import kotlin.jvm.optionals.getOrNull

object ModelRenderTypeLoader : SimpleSynchronousResourceReloadListener {
    override fun getFabricId(): ResourceLocation = BrokenCore.id("model_render_types")

    override fun onResourceManagerReload(rm: ResourceManager) {
        var count = 0
        for (block in BuiltInRegistries.BLOCK) {
            val id = BuiltInRegistries.BLOCK.getKey(block)
            if (id.namespace == "minecraft") continue

            val model = firstModel(rm, id) ?: continue
            val name = renderTypeOf(rm, model) ?: continue
            val type = vanillaType(name) ?: continue

            ClientBlockHandler.renderTypes[id] = type
            count++
        }
        BCClientFabric.LOGGER.info("Applied model render types for {} blocks", count)
    }

    private fun read(rm: ResourceManager, loc: ResourceLocation): JsonObject? =
        rm.getResource(loc).getOrNull()?.openAsReader()?.use { JsonParser.parseReader(it).asJsonObject }

    private fun firstModel(rm: ResourceManager, id: ResourceLocation): ResourceLocation? {
        val json = read(rm, id.withPath { "blockstates/$it.json" }) ?: return null
        json.getAsJsonObject("variants")?.entrySet()?.firstOrNull()?.let { return modelOf(it.value) }
        json.getAsJsonArray("multipart")?.firstOrNull()?.asJsonObject?.get("apply")?.let { return modelOf(it) }
        return null
    }

    private fun modelOf(e: JsonElement): ResourceLocation? {
        val obj = if (e.isJsonArray) e.asJsonArray.firstOrNull()?.asJsonObject else e.asJsonObject
        return obj?.get("model")?.asString?.let(ResourceLocation::parse)
    }

    private fun renderTypeOf(rm: ResourceManager, model: ResourceLocation): String? {
        var current = model
        repeat(16) {
            val json = read(rm, current.withPath { "models/$it.json" }) ?: return null
            json.get("render_type")?.asString?.let { return it }
            current = json.get("parent")?.asString?.let(ResourceLocation::parse) ?: return null
        }
        return null
    }

    private fun vanillaType(name: String): (() -> RenderType)? {
        val loc = ResourceLocation.parse(name)
        if (loc.namespace != "minecraft") return null
        return when (loc.path) {
            "solid" -> RenderType::solid
            "cutout" -> RenderType::cutout
            "cutout_mipped" -> RenderType::cutoutMipped
            "translucent" -> RenderType::translucent
            "tripwire" -> RenderType::tripwire
            else -> null
        }
    }
}