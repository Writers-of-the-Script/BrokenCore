package net.thebrokenscript.brokencore.api.media.video

import net.minecraft.resources.ResourceLocation

data class VideoDefinition(
    val video: ResourceLocation,
    val codec: String,
    val fps: Double,
    val durationMs: Long,
    val skippable: Boolean,
    val fadeInMs: Long,
    val fadeOutMs: Long,
    val audio: Boolean,
) {


    /** Inferred OGG location: same namespace and path as [video] but with .ogg extension. */
    val audioLocation: ResourceLocation
        get() {
            val name = video.path
                .substringAfterLast('/')
                .substringBeforeLast('.')

            return ResourceLocation.fromNamespaceAndPath(
                video.namespace,
                "video/$name"
            )
        }

    companion object {
        val SUPPORTED_CODECS = setOf("h264")
    }
}

