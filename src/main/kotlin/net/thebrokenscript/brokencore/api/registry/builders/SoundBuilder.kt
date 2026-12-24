package net.thebrokenscript.brokencore.api.registry.builders

import compat.net.neoforged.neoforge.common.data.SoundDefinition
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.util.LangUtil

/**
 * A builder for a sound.
 */
@RegistryDslMarker
open class SoundBuilder(
    parent: BrokenReg, name: ResourceLocation
) : SimpleBuilder<SoundBuilder, SoundEvent>(parent, Registries.SOUND_EVENT, name.path) {
    private val actualId = name

    // Override it so we can do this from other IDs
    override val id: ResourceLocation get() = actualId

    /**
     * The subtitle language key.
     */
    protected val subtitleKey =
        "subtitles.${id.namespace}.${id.path.replace('/', '.')}"

    /**
     * The localized subtitle for the sound, in the English (US) language file, or `en_us`.
     */
    @JvmField
    var subtitle: String? = LangUtil.getAutomaticName(id)

    /**
     * Whether to replace or overwrite existing entries.
     * This definitely makes sense... (I pulled the doc comment from some mappings)
     */
    @JvmField
    var replace: Boolean = false

    /**
     * The range this sound can be heard in.
     */
    @JvmField
    var range: Float? = null

    /**
     * The sound files this sound event will pull from.
     */
    @JvmField
    val files = mutableListOf<SoundDefinition.Sound>()

    /**
     * Use the "default file", which is just `assets/<namespace>/sounds/<id>.ogg`.
     */
    @JvmOverloads
    fun defaultFile(block: SoundFileBuilder.() -> Unit = {}) =
        SoundFileBuilder(this, id.path.replace(".", "/")).configure(block)

    /**
     * Use a custom file path.
     */
    @JvmOverloads
    fun file(path: String, block: SoundFileBuilder.() -> Unit = {}) = SoundFileBuilder(this, path).configure(block)

    /**
     * Use a custom file path, but as a [ResourceLocation].
     */
    @JvmOverloads
    fun file(path: ResourceLocation, block: SoundFileBuilder.() -> Unit = {}) =
        SoundFileBuilder(this, path).configure(block)

    /**
     * Use the "default file", and set streaming mode to [shouldStream].
     */
    @JvmOverloads
    fun simple(shouldStream: Boolean = false) = defaultFile { stream = shouldStream }

    /**
     * Explicitly force the data generator to not generate a subtitle for this sound.
     */
    fun noSubtitle() = apply {
        subtitle = null
    }

    override fun createObject(): SoundEvent = if (range != null) SoundEvent.createFixedRangeEvent(id, range!!)
    else SoundEvent.createVariableRangeEvent(id)

    override fun register() = super.register().also {
        parent.data.sounds[id] =
            SoundDefinition
                .definition()
                .with(*files.toTypedArray())
                .replace(replace)
                .apply { if (subtitle != null) subtitle(subtitleKey) }

        subtitle?.let { parent.data.lang[subtitleKey] = it }
    }
}