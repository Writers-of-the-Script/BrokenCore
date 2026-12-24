package net.thebrokenscript.brokencore.api.registry.builders

import com.google.gson.JsonObject
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.item.JukeboxSong
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import kotlin.jvm.optionals.getOrNull

/**
 * A builder for a jukebox song.
 */
@RegistryDslMarker
open class JukeboxSongBuilder(
    parent: BrokenReg, name: String,

    /**
     * The sound event for the song.
     */
    @JvmField var sound: Holder<SoundEvent>,

    /**
     * The length of the song, in seconds.
     */
    @JvmField var length: Number
) : SimpleBuilder<JukeboxSongBuilder, JukeboxSong>(parent, Registries.JUKEBOX_SONG, name) {
    protected val descriptionKey = "jukebox_song.${id.namespace}.${id.path}"

    @JvmField
    var comparatorOutput: Int = 15

    @JvmField
    var description: String? = null

    /**
     * Explicitly force the data generator to not generate a language key for this song.
     */
    fun noLang() = apply { description = null }

    protected fun createJson() = JsonObject().apply {
        addProperty("sound_event", sound.unwrapKey().getOrNull()!!.location().toString())
        addProperty("length_in_seconds", length.toFloat())
        addProperty("comparator_output", comparatorOutput)
        add("description", JsonObject().apply { addProperty("translate", descriptionKey) })
    }

    override fun createObject(): JukeboxSong =
        JukeboxSong(sound, Component.translatable(descriptionKey), length.toFloat(), comparatorOutput)

    override fun register() = super.register().also {
        description?.let { parent.data.lang[descriptionKey] = it }

        parent.data.jukeboxSongs.register {
            parent.data.jukeboxSongs.accept("data/${id.namespace}/jukebox_song/${id.path}.json" to createJson())
        }
    }
}