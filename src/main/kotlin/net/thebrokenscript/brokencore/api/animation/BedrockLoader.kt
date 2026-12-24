package net.thebrokenscript.brokencore.api.animation

import com.google.gson.JsonParser
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ReloadableResourceManager
import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import net.thebrokenscript.brokencore.api.animation.BedrockAnimationLibrary.Companion.parse
import net.thebrokenscript.brokencore.api.util.annotation.ExperimentalAnimationApi
import net.thebrokenscript.brokencore.api.dsl.removePrefix
import net.thebrokenscript.brokencore.api.dsl.removeSuffix

@ExperimentalAnimationApi
object BedrockLoader {
    private val animationLibraries: HashMap<ResourceLocation, BedrockAnimationLibrary> = HashMap()
    val models: HashMap<ResourceLocation, BedrockModel> = HashMap()


    fun getAnimationLibrary(resourceLocation: ResourceLocation): BedrockAnimationLibrary? {
        return animationLibraries[resourceLocation]?.copy()
    }

    fun init() {
        if (Minecraft.getInstance() == null) return

        val manager = Minecraft.getInstance().resourceManager as ReloadableResourceManager

        manager.registerReloadListener(ResourceManagerReloadListener {
            val oldLibs = ArrayList(animationLibraries.values)

            animationLibraries.clear()
            models.clear()

            for (id in manager.listResources(
                "bedrock/model"
            ) { path -> path.path.endsWith(".geo.json") }.keys.stream().toList()) {
                try {
                    manager.getResource(id).orElseThrow().open().use { stream ->
                        val id = id.removeSuffix(".geo.json").removePrefix("bedrock/model/")

                        models.put(
                            id, BedrockModel.parse(
                                JsonParser.parseString(String(stream.readAllBytes())).getAsJsonObject()
                            ) { location -> RenderType.entityCutout(location) })
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            for (id in manager.listResources(
                "bedrock/animation"
            ) { path -> path.path.endsWith(".animation.json") }.keys.stream().toList()) {
                try {
                    manager.getResource(id).orElseThrow().open().use { stream ->
                        val id = id.removeSuffix(".animation.json").removePrefix("bedrock/animation/")

                        animationLibraries.put(
                            id, parse(JsonParser.parseString(String(stream.readAllBytes())).getAsJsonObject(), id)
                        )
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            oldLibs.forEach(BedrockAnimationLibrary::outdate)

        })
    }
}