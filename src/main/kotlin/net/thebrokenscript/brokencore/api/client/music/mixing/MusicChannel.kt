package net.thebrokenscript.brokencore.api.client.music.mixing

import com.mojang.blaze3d.audio.Channel
import net.minecraft.client.sounds.AudioStream
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffect
import net.thebrokenscript.brokencore.impl.mixin.client.features.sounds.ChannelAccessor
import org.jcodec.common.model.AudioBuffer

class MusicChannel internal constructor(val slot: Int, mixer: MusicMixer) {
    val bufferSize by mixer::bufferSize
    private var currentBufferSize = bufferSize

    var used = false; @JvmSynthetic internal set
    private lateinit var bufferStream: AudioStream

    @JvmSynthetic
    internal fun updateBufferStream() {

    }

    private val fx by lazy {
        Array<AudioEffect<*>?>(10) {
            null
        }
    }

    @get:JvmSynthetic
    internal val channel: Channel by lazy {
        val new = ChannelAccessor.`bc$create`()
        used = true
        new
    }
    var volume = 1.0f
        set(v) {
            channel.setVolume(v)
            field = v
        }
    var pitch = 1.0f
        set(v) {
            channel.setPitch(v)
            field = v
        }
    fun removeEffect(index: Int) {
        if (index in fx.indices) {
            fx[index]?.destroy()
            fx[index] = null
        } else ArrayIndexOutOfBoundsException(index).printStackTrace()
    }

    fun addEffect(effect: AudioEffect<*>, index: Int) {
        if (index in fx.indices) {
            fx[index] = effect
            effect.create(channel)
            effect.connect(channel)
        } else ArrayIndexOutOfBoundsException(index).printStackTrace()
    }
}