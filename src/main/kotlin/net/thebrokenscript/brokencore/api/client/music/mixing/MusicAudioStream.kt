package net.thebrokenscript.brokencore.api.client.music.mixing

import net.minecraft.client.sounds.AudioStream
import net.minecraft.client.sounds.FiniteAudioStream
import net.thebrokenscript.brokencore.api.dsl.pick
import java.nio.ByteBuffer
import javax.sound.sampled.AudioFormat

class MusicAudioStream(
    @JvmSynthetic internal val stream: FiniteAudioStream,
    val mixer: MusicMixer
) : AudioStream {
    override fun getFormat() = mixer.format
    override fun read(size: Int): ByteBuffer = stream.read(mixer.bufferSize)
    override fun close() {}
}