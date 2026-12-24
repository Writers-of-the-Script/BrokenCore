package net.thebrokenscript.brokencore.api.media.video

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import org.slf4j.LoggerFactory

@SideOnly(Side.CLIENT)
object VideoLoader {

    private val LOGGER = LoggerFactory.getLogger("BrokenCore/video")

    /**
     * Loads and parses a cutscene definition from `assets/<namespace>/video/<path>.json`.
     * Returns null and logs on any failure.
     */
    @JvmStatic
    fun load(location: ResourceLocation): VideoDefinition? {
        val jsonLoc = ResourceLocation.fromNamespaceAndPath(
            location.namespace,
            "video/${location.path}.json"
        )

        val json: JsonObject = try {
            Minecraft.getInstance().resourceManager.open(jsonLoc).use { stream ->
                JsonParser.parseReader(stream.reader()).asJsonObject
                    ?: run {
                        LOGGER.error("[BrokenCore] Cutscene JSON is not an object: {}", jsonLoc)
                        return null
                    }
            }
        } catch (e: Exception) {
            LOGGER.error("[BrokenCore] Failed to open cutscene JSON: {}", jsonLoc, e)
            return null
        }

        return try {
            val codec = json["codec"]?.asString ?: "h264"
            if (codec !in VideoDefinition.SUPPORTED_CODECS) {
                LOGGER.error(
                    "[BrokenCore] Unsupported codec '{}' in cutscene {}. Supported: {}",
                    codec, jsonLoc, VideoDefinition.SUPPORTED_CODECS
                )
                return null
            }

            VideoDefinition(
                video = ResourceLocation.parse(json.get("video").asString),
                codec = codec,
                fps = json.get("fps").asDouble,
                durationMs = json.get("duration_ms").asLong,
                skippable = json.get("skippable")?.asBoolean ?: false,
                fadeInMs = json.get("fade_in_ms")?.asLong ?: 0L,
                fadeOutMs = json.get("fade_out_ms")?.asLong ?: 0L,
                audio = json.get("audio")?.asBoolean ?: false,
            )
        } catch (e: Exception) {
            LOGGER.error("[BrokenCore] Failed to parse cutscene JSON: {}", jsonLoc, e)
            null
        }
    }
}
