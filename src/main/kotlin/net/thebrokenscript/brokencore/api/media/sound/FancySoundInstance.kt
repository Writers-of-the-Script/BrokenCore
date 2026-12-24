package net.thebrokenscript.brokencore.api.media.sound

import kotlinx.coroutines.runBlocking
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.client.resources.sounds.TickableSoundInstance
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.void
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffect
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.BrokenCoreInternal
import org.lwjgl.openal.AL10
import org.lwjgl.openal.AL11
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/**
 * An extended [SimpleSoundInstance] that enables usage of OpenAL effects (via [AudioEffect]s),
 * finer control over the channel, tick-based changes, and more customization.
 */
@SideOnly(Side.CLIENT)
@Suppress("SuspendCoroutineLacksCancellationGuarantees", "unused")
open class FancySoundInstance(
    val soundEvent: SoundEvent,
    source: SoundSource,
    volume: Float,
    pitch: Float,
    looping: Boolean,
    random: RandomSource,
    x: Double,
    y: Double,
    z: Double,
    override var persistAcrossDimensions: Boolean = false,
) : SimpleSoundInstance(soundEvent, source, volume, pitch, random, x, y, z), TickableSoundInstance, FancyAudioMarker {
    init {
        super.looping = looping
    }
    constructor(
        soundEvent: SoundEvent,
        source: SoundSource,
        volume: Float,
        pitch: Float,
        looping: Boolean,
        random: RandomSource,
        persistAcrossDimensions: Boolean = false,
    ) : this(
        soundEvent,
        source,
        volume,
        pitch,
        looping,
        random,
        0.0,
        0.0,
        0.0,
        persistAcrossDimensions = persistAcrossDimensions
    )
    // Java fields should be fine to "hide" here, Kotlin generates getters/setters that shouldn't override the name
    // This is just done to expose the variables

    fun setAttenuation(
        referenceDistance: Float,
        maxDistance: Float,
        rolloff: Float
    ) {
        fun apply() {
            channel?.execute {
                AL10.alSourcef(it.source, AL10.AL_REFERENCE_DISTANCE, referenceDistance)
                AL10.alSourcef(it.source, AL10.AL_MAX_DISTANCE, maxDistance)
                AL10.alSourcef(it.source, AL10.AL_ROLLOFF_FACTOR, rolloff)
            }
        }

        if (channel != null) {
            apply()
        } else {
            setupQueue.add(::apply)
        }
    }

    /**
     * The volume modifier of the sound. Capped at 1f.
     * If you need something higher, use the [gain] property.
     */
    @get:JvmName("getSoundVolume")
    @Suppress("PROPERTY_HIDES_JAVA_FIELD")
    var volume: Float
        get() = super.volume
        set(value) {
            super.volume = value
        }

    /**
     * The pitch modifier of the sound. Capped at 1f.
     */
    @get:JvmName("getSoundPitch")
    @Suppress("PROPERTY_HIDES_JAVA_FIELD")
    var pitch: Float
        get() = super.pitch
        set(value) {
            super.pitch = value
        }

    /**
     * Whether the sound should loop infinitely.
     */
    @Suppress("PROPERTY_HIDES_JAVA_FIELD")
    var looping: Boolean
        get() = super.looping
        set(value) {
            super.looping = value
        }

    /**
     * The current position of the sound in seconds.
     */
    var time: Float
        get() = runBlocking { suspendCoroutine { getTimeAsync(it::resume) } }
        set(value) = channel?.execute { AL11.alSourcef(it.source, AL11.AL_SEC_OFFSET, value) }.void()

    /**
     * The duration of the sound in seconds.
     */
    val duration get() = runBlocking { suspendCoroutine { getDurationAsync(it::resume) } }

    private fun getTimeAsync(cb: (Float) -> Unit) =
        channel?.execute { cb(AL11.alGetSourcef(it.source, AL11.AL_SEC_OFFSET)) }

    private fun getDurationAsync(cb: (Float) -> Unit) {
        channel?.execute {
            val buf = AL11.alGetSourcei(it.source, AL11.AL_BUFFER)
            val size = AL11.alGetBufferi(buf, AL11.AL_SIZE).toFloat()
            val freq = AL11.alGetBufferi(buf, AL11.AL_FREQUENCY).toFloat()
            val chan = AL11.alGetBufferi(buf, AL11.AL_CHANNELS).toFloat()
            val bits = AL11.alGetBufferi(buf, AL11.AL_BITS).toFloat()

            cb(size / (freq * chan * (bits / 8f)))
        }
    }

    override fun canStartSilent() = true

    /**
     * The overall gain value (in dB) of the sound.
     */
    var gain = 1f

    /**
     * Callbacks that will be fired when the sound ends.
     * If the sound loops indefinitely, it will only be called if/when it is manually stopped.
     */
    var onEnded = mutableListOf<(FancySoundInstance) -> Unit>()

    private var didFinish = false

    /**
     * Minecraft's internal audio channel associated with this sound instance.
     */
    protected val channel get() = MC.soundManager.engine.instanceToChannel[this]

    override fun isStopped(): Boolean = (channel?.isStopped ?: true) && !looping

    /**
     * Stop the sound and fire the ended callback(s).
     */
    internal fun stopHandler() {
        if (didFinish) return

        didFinish = true

        if (channel?.isStopped != true) channel?.execute { it.stop() }

        MC.soundManager.stop(this)
        onEnded.forEach { it(this) }
    }

    /**
     * Stop the sound.
     */
    fun stop() {
        FancyAudio.stop(this)
    }

    override fun tick() {
        channel?.execute {
            AL10.alSourcef(it.source, AL10.AL_GAIN, gain)

            // Override max gain otherwise it won't apply higher values :P
            AL10.alSourcef(it.source, AL10.AL_MAX_GAIN, gain)

            val sourceVolume = if (source != SoundSource.MASTER) MC.options.getSoundSourceVolume(source) else 1f

            it.setVolume(volume * sourceVolume)
            it.setPitch(pitch)

            it.updateStream()

            if (it.stopped() && !didFinish) {
                stopHandler()

                if (looping) {
                    it.play()
                } else {
                    onEnded.forEach { cb -> cb(this) }
                }
            }
        }
    }

    protected var setupQueue = ConcurrentLinkedQueue<() -> Unit>()

    /**
     * The internal callback for when the channel is ready, executed by the sound engine.
     */
    @BrokenCoreInternal
    fun channelReady() {
        var el = setupQueue.poll()

        while (el != null) {
            el()
            el = setupQueue.poll()
        }
    }

    /**
     * Add an audio effect to the sound.
     */
    fun addEffect(effect: AudioEffect<*>) {
        val ch = channel
        if (ch != null) {
            ch.execute { it.addEffect(effect) }
        } else {
            setupQueue.add { channel?.execute { it.addEffect(effect) } }
        }
    }

    /**
     * Remove an audio effect from the sound.
     */
    fun removeEffect(effect: ResourceLocation) {
        val ch = channel

        if (ch != null) {
            ch.execute { it.removeEffect(effect) }
        } else {
            setupQueue.add { channel?.execute { it.removeEffect(effect) } }
        }
    }
}