package net.thebrokenscript.brokencore.api.client.music.mixing

import net.thebrokenscript.brokencore.api.dsl.pick
import javax.sound.sampled.AudioFormat

class MusicMixer(
    sampleRate: Int = 44100,
    stereo: Boolean = true,
    sixteenBit: Boolean = false,
    val signed: Boolean = true,
) {
    var time = 0.0
    var format: AudioFormat = update(); private set

    val streamChannelCount = stereo.pick(2, 1)
    val bitDepth = sixteenBit.pick(16, 8)

    var bufferSize = 512; @JvmSynthetic internal set(v) {
        field = v
        format = update()
    }
    var sampleRate = sampleRate; @JvmSynthetic internal set(v) {
        field = v
        format =update()
    }

    private fun update(): AudioFormat {
        return AudioFormat(
            sampleRate.toFloat(),
            bitDepth,
            streamChannelCount,
            signed, true
        )
    }


    val channels = Array<MusicChannel?>(25) {
        MusicChannel(it, this)
    }


}