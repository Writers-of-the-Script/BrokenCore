/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.common.data

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import net.minecraft.resources.ResourceLocation

/**
 * Contains all the data to completely define a sound event.
 */
class SoundDefinition private constructor() {
    /**
     * Identifies a specific sound that has to be played in a sound event, along with
     * all the necessary parameters.
     *
     *
     * If any of the optional parameters (i.e. the ones that aren't required to
     * obtain an instance of this class) are unset, their default values will be
     * used instead. The list of defaults is available in the text that follows:
     *
     *
     *  * Volume: 1.0F
     *  * Pitch: 1.0F
     *  * Weight: 1
     *  * Stream: false
     *  * Attenuation Distance: 16
     *  * Preload: false
     *
     */
    class Sound private constructor(private val name: ResourceLocation, private val type: SoundType) {
        // Optional parameters, available in specs
        private var volume: Float = DEFAULT_VOLUME
        private var pitch: Float = DEFAULT_PITCH
        private var weight: Int = DEFAULT_WEIGHT
        private var stream: Boolean = DEFAULT_STREAM
        private var attenuationDistance: Int = DEFAULT_ATTENUATION_DISTANCE
        private var preload: Boolean = DEFAULT_PRELOAD

        /**
         * Sets the volume of this specific sound.
         *
         *
         * The volume of a sound represents how **loud** the sound is when played.
         *
         * @param volume The volume to set. It must be higher than 0.
         * @return This sound for chaining.
         */
        fun volume(volume: Double): Sound {
            return this.volume(volume.toFloat())
        }

        /**
         * Sets the volume of this specific sound.
         *
         *
         * The volume of a sound represents how **loud** the sound is when played.
         *
         * @param volume The volume to set. It must be higher than 0.
         * @return This sound for chaining.
         */
        fun volume(volume: Float): Sound {
            // Wiki specifies that volume cannot be higher than 1.0F, but I don't see any checks in vanilla nor in the
            // original specs (https://www.reddit.com/r/Minecraft/comments/1ont25/snapshot_13w42a_has_been_released/cctryvp/)
            // Set at own risk
            require(!(volume <= 0.0f)) {
                "Volume must be positive for sound " + this.name + ", but instead got " + volume
            }
            this.volume = volume
            return this
        }

        /**
         * Sets the pitch of this specific sound.
         *
         *
         * The pitch of a sound represents how **high** or **low** the sound is
         * when played.
         *
         * @param pitch The pitch to set. It must be higher than 0.
         * @return This sound for chaining.
         */
        fun pitch(pitch: Double): Sound {
            return this.pitch(pitch.toFloat())
        }

        /**
         * Sets the pitch of this specific sound.
         *
         *
         * The pitch of a sound represents how **high** or **low** the sound is
         * when played.
         *
         * @param pitch The pitch to set. It must be higher than 0.
         * @return This sound for chaining.
         */
        fun pitch(pitch: Float): Sound {
            require(!(pitch <= 0.0f)) {
                "Pitch must be positive for sound " + this.name + ", but instead got " + pitch
            }
            this.pitch = pitch
            return this
        }

        /**
         * Sets the weight of this specific sound.
         *
         *
         * The weight represents how likely it is for this sound to be played when the respective
         * event is triggered. This value is ignored when there is only one sound per event.
         *
         * @param weight The weight to set. It must be higher than 0.
         * @return This sound for chaining.
         */
        fun weight(weight: Int): Sound {
            require(weight > 0) {
                "Weight has to be a positive number in sound " + this.name + ", but instead got " + weight
            }
            this.weight = weight
            return this
        }

        /**
         * Sets whether this sound should be streamed or not.
         *
         *
         * In this context, streaming refers to reading the file on disk as needed instead of
         * loading the whole set in memory. This is useful in case of longer sounds, like records
         * and music (usually more than a minute).
         *
         * @param stream Whether the sound should be streamed or not.
         * @return This sound for chaining.
         */
        /**
         * Sets this sound to a streamed sound.
         *
         *
         * In this context, streaming refers to reading the file on disk as needed instead of
         * loading the whole set in memory. This is useful in case of longer sounds, like records
         * and music (usually more than a minute).
         *
         *
         * This is equivalent to a call to [.stream] with a value of true.
         *
         * @return This sound for chaining
         */
        @JvmOverloads
        fun stream(stream: Boolean = true): Sound {
            this.stream = stream
            return this
        }

        /**
         * Sets the attenuation distance of the sound.
         *
         *
         * This represents how far this sound will be heard, in blocks. While the specs don't
         * require so, it is suggested to keep this value positive.
         *
         * @param attenuationDistance The attenuation distance to set.
         * @return This sound for chaining.
         */
        fun attenuationDistance(attenuationDistance: Int): Sound {
            this.attenuationDistance = attenuationDistance
            return this
        }

        /**
         * Sets whether this sound should be preloaded or not.
         *
         *
         * A preloaded sound identifies a sound that is loaded in memory as soon as the resource
         * pack is loaded, without having to wait for the sound to be ready to stream. It is suggested
         * to keep this to `false`, unless you are using it for a highly recurring sound (e.g.
         * underwater ambient sounds).
         *
         * @param preload Whether the sound should be preloaded or not.
         * @return This sound for chaining.
         */
        /**
         * Marks this sound as needing to be preloaded.
         *
         *
         * A preloaded sound identifies a sound that is loaded in memory as soon as the resource
         * pack is loaded, without having to wait for the sound to be ready to stream. It is suggested
         * to keep this to `false`, unless you are using it for a highly recurring sound (e.g.
         * underwater ambient sounds).
         *
         *
         * This is equivalent to a call to [.preload] with a value of true.
         *
         * @return This sound for chaining.
         */
        @JvmOverloads
        fun preload(preload: Boolean = true): Sound {
            this.preload = preload
            return this
        }

        fun name(): ResourceLocation {
            return this.name
        }

        fun type(): SoundType {
            return this.type
        }

        fun serialize(): JsonElement {
            if (this.canBeInShortForm()) {
                return JsonPrimitive(this.stripMcPrefix(this.name))
            }

            val json = JsonObject()

            json.addProperty("name", this.stripMcPrefix(this.name))

            if (this.type != DEFAULT_TYPE) json.addProperty("type", this.type.jsonString)
            if (this.volume != DEFAULT_VOLUME) json.addProperty("volume", this.volume)
            if (this.pitch != DEFAULT_PITCH) json.addProperty("pitch", this.pitch)
            if (this.weight != DEFAULT_WEIGHT) json.addProperty("weight", this.weight)
            if (this.stream != DEFAULT_STREAM) json.addProperty("stream", this.stream)
            if (this.preload != DEFAULT_PRELOAD) json.addProperty("preload", this.preload)

            if (this.attenuationDistance != DEFAULT_ATTENUATION_DISTANCE) json.addProperty(
                "attenuation_distance", this.attenuationDistance
            )

            return json
        }

        private fun canBeInShortForm(): Boolean {
            return this.type == DEFAULT_TYPE && this.volume == DEFAULT_VOLUME && this.pitch == DEFAULT_PITCH && this.weight == DEFAULT_WEIGHT && this.stream == DEFAULT_STREAM && this.attenuationDistance == DEFAULT_ATTENUATION_DISTANCE && this.preload == DEFAULT_PRELOAD
        }

        private fun stripMcPrefix(name: ResourceLocation): String {
            return if ("minecraft" == name.namespace) name.path else name.toString()
        }

        companion object {
            private val DEFAULT_TYPE = SoundType.SOUND
            private const val DEFAULT_VOLUME = 1.0f
            private const val DEFAULT_PITCH = 1.0f
            private const val DEFAULT_WEIGHT = 1
            private const val DEFAULT_STREAM = false
            private const val DEFAULT_ATTENUATION_DISTANCE = 16
            private const val DEFAULT_PRELOAD = false

            /**
             * Creates a new sound with the given name and type.
             *
             * @param name The name of the sound to create.
             * @param type The type of sound to create.
             */
            fun sound(name: ResourceLocation, type: SoundType): Sound {
                return Sound(name, type)
            }
        }
    }

    /**
     * Represents the type of sound that the [Sound] object represents.
     */
    enum class SoundType(val jsonString: String) {
        /**
         * Identifies a "normal" sound.
         *
         *
         * In a "normal" sound, the `name` is considered a file name, which
         * the game attempts to load from the currently loaded resource packs.
         */
        SOUND("sound"),

        /**
         * Identifies a "redirect" sound.
         *
         *
         * In a "redirect" sound, the `name` of the sound is treated as the
         * name of another `SoundEvent`, which will be queried. Processing is
         * then deferred to that specific sound event, recursively as needed.
         */
        EVENT("event");
    }

    private val sounds: MutableList<Sound> = mutableListOf()
    private var replace = false
    private var subtitle: String? = null

    /**
     * Sets whether this definition should replace any other definition for the
     * same sound event previously applied, rather than overwriting it.
     *
     * @param replace Whether this definition replaces or not.
     * @return This definition for chaining.
     */
    fun replace(replace: Boolean): SoundDefinition {
        this.replace = replace
        return this
    }

    /**
     * Sets the language key for the subtitle that will be displayed whenever this
     * sound is being played.
     *
     *
     * The subtitle is optional and the game will skip displaying it if it
     * isn't present.
     *
     * @param subtitle The subtitle to display, or null to disable.
     * @return This definition for chaining.
     */
    fun subtitle(subtitle: String?): SoundDefinition {
        this.subtitle = subtitle
        return this
    }

    /**
     * Adds the given sound to this sound definition.
     *
     * @param sound The sound to add.
     * @return This definition for chaining.
     */
    fun with(sound: Sound): SoundDefinition {
        this.sounds.add(sound)
        return this
    }

    /**
     * Adds the given sounds to this sound definition.
     *
     * @param sounds The sounds to add.
     * @return This definition for chaining.
     */
    fun with(vararg sounds: Sound) = apply { this.sounds.addAll(sounds) }

    fun soundList(): MutableList<Sound> = this.sounds

    fun serialize(): JsonObject {
        check(!this.sounds.isEmpty()) { "Unable to serialize a sound definition that has no sounds!" }

        val json = JsonObject()

        if (this.replace) json.addProperty("replace", true)
        if (this.subtitle != null) json.addProperty("subtitle", this.subtitle)

        json.add("sounds", JsonArray().apply {
            this@SoundDefinition.sounds.stream().map(Sound::serialize).forEach(this::add)
        })

        return json
    }

    companion object {
        /**
         * Creates a new [SoundDefinition], which will host a set of
         * [Sound]s and the necessary parameters.
         */
        fun definition(): SoundDefinition = SoundDefinition()
    }
}
