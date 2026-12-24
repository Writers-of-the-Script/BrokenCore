package net.thebrokenscript.brokencore.api.media.sound

import kotlinx.coroutines.runBlocking
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.phys.Vec3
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
 * An extended [AbstractTickableSoundInstance] that enables usage of OpenAL effects (via [AudioEffect]s),
 * finer control over the channel, tick-based changes, and more customization.
 * Unlike [FancyEntitySoundInstance], this is anchored to a fixed/updatable world position instead of an [net.minecraft.world.entity.Entity].
 */
@SideOnly(Side.CLIENT)
@Suppress("SuspendCoroutineLacksCancellationGuarantees", "unused")
open class FancyPositionedSoundInstance(
    soundEvent: SoundEvent,
    source: SoundSource,
    volume: Float,
    pitch: Float,
    pos: Vec3,
    looping: Boolean,
    random: RandomSource,
    override var persistAcrossDimensions: Boolean = false,
) : AbstractTickableSoundInstance(soundEvent, source, random), FancyAudioMarker {
    init {
        this.looping = looping
        this.x = pos.x
        this.y = pos.y
        this.z = pos.z
        super.volume = volume
        super.pitch = pitch
    }

    /**
     * Called each tick to determine whether the sound should keep playing, and where.
     * Return null to stop the sound (e.g. block no longer present), or the updated position.
     */
    var positionSupplier: (() -> Vec3?)? = null

    @get:JvmName("getSoundVolume")
    @Suppress("PROPERTY_HIDES_JAVA_FIELD")
    var soundVolume: Float
        get() = super.volume
        set(value) {
            super.volume = value
        }

    @get:JvmName("getSoundPitch")
    @Suppress("PROPERTY_HIDES_JAVA_FIELD")
    var soundPitch: Float
        get() = super.pitch
        set(value) {
            super.pitch = value
        }

    var time: Float
        get() = runBlocking { suspendCoroutine { getTimeAsync(it::resume) } }
        set(value) = channel?.execute { AL11.alSourcef(it.source, AL11.AL_SEC_OFFSET, value) }.void()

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

    var gain = 1f

    var onEnded = mutableListOf<(FancyPositionedSoundInstance) -> Unit>()

    private var didFinish = false

    protected val channel get() = MC.soundManager.engine.instanceToChannel[this]

    override fun isStopped(): Boolean {
        val ch = channel ?: return false
        return ch.isStopped && !looping
    }

    internal fun stopHandler() {
        if (didFinish) return

        didFinish = true

        if (channel?.isStopped != true) channel?.execute { it.stop() }

        MC.soundManager.stop(this)
        onEnded.forEach { it(this) }
    }

    fun stopSFX() {
        FancyAudio.stop(this)
    }

    override fun tick() {
        channel?.execute {
            val newPos = positionSupplier?.invoke()

            if (positionSupplier != null && newPos == null) {
                stopSFX()
                return@execute
            }

            if (newPos != null) {
                this.x = newPos.x
                this.y = newPos.y
                this.z = newPos.z
            }

            it.setSelfPosition(Vec3(x, y, z))

            AL10.alSourcef(it.source, AL10.AL_GAIN, gain)
            AL10.alSourcef(it.source, AL10.AL_MAX_GAIN, gain)

            val sourceVolume = if (source != SoundSource.MASTER) MC.options.getSoundSourceVolume(source) else 1f

            it.setVolume(soundVolume * sourceVolume)
            it.setPitch(soundPitch)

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

    val isActive: Boolean get() = channel != null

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

    fun addEffect(effect: AudioEffect<*>) {
        val ch = channel

        if (ch != null) {
            ch.execute { it.addEffect(effect) }
        } else {
            setupQueue.add { channel?.execute { it.addEffect(effect) } }
        }
    }

    fun removeEffect(effect: ResourceLocation) {
        val ch = channel

        if (ch != null) {
            ch.execute { it.removeEffect(effect) }
        } else {
            setupQueue.add { channel?.execute { it.removeEffect(effect) } }
        }
    }
}