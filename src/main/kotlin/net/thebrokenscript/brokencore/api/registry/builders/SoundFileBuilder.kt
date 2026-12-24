package net.thebrokenscript.brokencore.api.registry.builders

import compat.net.neoforged.neoforge.common.data.SoundDefinition
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker

/**
 * A builder for a sound file.
 */
class SoundFileBuilder(private val parent: SoundBuilder, private var path: ResourceLocation) {
    /**
     * The sound type.
     */
    @JvmField
    var type = SoundDefinition.SoundType.SOUND

    /**
     * The sound's volume.
     */
    @JvmField
    var volume: Float? = null

    /**
     * The sound's pitch.
     */
    @JvmField
    var pitch: Float? = null

    /**
     * The sound's weight for random selection if there are multiple files.
     */
    @JvmField
    var weight: Int? = null

    /**
     * The sound's attenuation distance.
     */
    @JvmField
    var attenuationDistance: Int? = null

    /**
     * Whether the file should be streamed or not.
     */
    @JvmField
    var stream: Boolean = false

    /**
     * Whether the file should be preloaded or not.
     */
    @JvmField
    var preload: Boolean = false

    constructor(parent: SoundBuilder, path: String) : this(parent, parent.parent.id(path))

    /**
     * Create a [SoundDefinition.Sound] based on this builder.
     */
    fun create() = SoundDefinition.Sound.sound(path, type).apply {
        volume?.let { volume(it) }
        pitch?.let { pitch(it) }
        weight?.let { weight(it) }
        attenuationDistance?.let { attenuationDistance(it) }

        stream(stream)
        preload(preload)
    }

    /**
     * Configure this in a nice DSL-like block.
     */
    fun configure(block: SoundFileBuilder.() -> Unit) = block(this).run { register() }

    /**
     * Register this, returning the parent [SoundBuilder].
     */
    fun register() = parent.apply { files += create() }
}