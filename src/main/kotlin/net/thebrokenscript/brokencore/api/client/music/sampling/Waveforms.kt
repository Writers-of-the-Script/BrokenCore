package net.thebrokenscript.brokencore.api.client.music.sampling

import it.unimi.dsi.fastutil.bytes.ByteConsumer
import it.unimi.dsi.fastutil.shorts.ShortConsumer
import net.thebrokenscript.brokencore.api.client.music.mixing.MusicMixer
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import org.lwjgl.BufferUtils
import java.nio.ByteBuffer
import javax.sound.sampled.AudioFormat
import kotlin.math.PI
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.truncate


sealed class Waveform<T: Number>(protected val mixer: MusicMixer, hertz: Int) {
    @JvmSynthetic internal val buffer = genBuffer()
    abstract val bufferStride: Int
    private var lastKnownSampleRate = mixer.sampleRate
    protected var ulp = lastKnownSampleRate / hertz * buffer.limit()
    val iterationCount get() = mixer.bufferSize / bufferStride

    var hertz = hertz; @JvmSynthetic internal set(v) {
        field = v
        updatePrecomputedValues()
    }

    private fun updatePrecomputedValues() {
        if (mixer.sampleRate != lastKnownSampleRate) lastKnownSampleRate = mixer.sampleRate
        ulp = lastKnownSampleRate / hertz * buffer.limit()
    }
    abstract fun genBuffer(): ByteBuffer
}

abstract class Waveform8(mixer: MusicMixer, hertz: Int, @JvmField val format: AudioFormat) : Waveform<Byte>(mixer, hertz), DynamicByteSampleSource {
    override val bufferStride = 1
    override val chunkSize by mixer::bufferSize

    override fun readChunk(output: ByteConsumer): Boolean {
        var index = buffer.limit() * mixer.time.toInt()
        repeat(iterationCount) {
            if (index >= buffer.limit()) index %= buffer.limit()
            output.accept(index.toByte())
            index += ulp
        }
        return true
    }
    final override fun getFormat() = format
    override fun close() {}
}

abstract class Waveform16(mixer: MusicMixer, hertz: Int, @JvmField val format: AudioFormat) : Waveform<Short>(mixer, hertz), DynamicShortSampleSource {
    override val bufferStride = 2
    override val chunkSize by mixer::bufferSize

    override fun readChunk(output: ShortConsumer): Boolean {
        var index = buffer.limit() * mixer.time.toInt()
        repeat(iterationCount) {
            if (index >= (buffer.limit() shr 2)) index %= buffer.limit() shr 2
            output.accept(buffer.getShort(index shl 2))
            index += ulp
        }
        return true
    }

    final override fun getFormat() = format
    override fun close() {}
}


class SineWaveform16(mixer: MusicMixer, hertz: Int, format: AudioFormat) : Waveform16(mixer, hertz, format) {
    override fun genBuffer() = PrecomputedWaveforms.sine16Bit
}

class SineWaveform8(mixer: MusicMixer, hertz: Int, format: AudioFormat) : Waveform8(mixer, hertz, format) {
    override fun genBuffer() = PrecomputedWaveforms.sine8Bit
}

class TriangleWaveform16(mixer: MusicMixer, hertz: Int, format: AudioFormat) : Waveform16(mixer, hertz, format) {
    override fun genBuffer() = PrecomputedWaveforms.triangle16Bit
}

class TriangleWaveform8(mixer: MusicMixer, hertz: Int, format: AudioFormat) : Waveform8(mixer, hertz, format) {
    override fun genBuffer() = PrecomputedWaveforms.triangle8Bit
}

class SawWaveform16(mixer: MusicMixer, hertz: Int, format: AudioFormat) : Waveform16(mixer, hertz, format) {
    override fun genBuffer() = PrecomputedWaveforms.saw16Bit
}

class SawWaveform8(mixer: MusicMixer, hertz: Int, format: AudioFormat) : Waveform8(mixer, hertz, format) {
    override fun genBuffer() = PrecomputedWaveforms.saw8Bit
}

class SquareWaveform16(mixer: MusicMixer, hertz: Int, format: AudioFormat) : Waveform16(mixer, hertz, format) {
    override fun genBuffer() = PrecomputedWaveforms.square16Bit
}

class SquareWaveform8(mixer: MusicMixer, hertz: Int, format: AudioFormat) : Waveform8(mixer, hertz, format) {
    override fun genBuffer() = PrecomputedWaveforms.square8Bit
}


@ForceRuntimeInit
object PrecomputedWaveforms {
    // all this together will take (excluding jvm added overhead)
    // 853752 bytes in memory or ~853 kb

    @JvmSynthetic internal val triangle8Bit: ByteBuffer
    @JvmSynthetic internal val triangle16Bit: ByteBuffer
    @JvmSynthetic internal val sine8Bit: ByteBuffer
    @JvmSynthetic internal val sine16Bit: ByteBuffer
    @JvmSynthetic internal val saw8Bit: ByteBuffer
    @JvmSynthetic internal val saw16Bit: ByteBuffer
    @JvmSynthetic internal val square8Bit: ByteBuffer
    @JvmSynthetic internal val square16Bit: ByteBuffer

    init {
        triangle8Bit = create8BitTriangleWave()
        triangle16Bit = create16BitTriangleWave()
        sine8Bit = create8BitSineWave()
        sine16Bit = create16BitSineWave()
        saw8Bit = create8BitSawWave()
        saw16Bit = create16BitSawWave()
        square8Bit = ByteBuffer.allocate(4).apply {
            put(byteArrayOf(0, -128, 127))
        }
        square16Bit = ByteBuffer.allocate(8).apply {
            putShort(0)
            putShort(-32768)
            putShort(32767)
        }
    }

    private fun create16BitTriangleWave(): ByteBuffer {
        val buffer = ByteBuffer.allocate(262140)
        for (i in 0..32767) buffer.putShort(i.toShort())
        for (i in -32767..32767) buffer.putShort((-i - 1).toShort())
        for (i in -32767..-1) buffer.putShort(i.toShort())
        return buffer
    }
    private fun create8BitTriangleWave(): ByteBuffer {
        val buffer = ByteBuffer.allocate(510)
        for (i in 0..127) buffer.put(i.toByte())
        for (i in -127..127) buffer.put((-i - 1).toByte())
        for (i in -127..-1) buffer.put(i.toByte())
        return buffer
    }

    private fun create8BitSawWave(): ByteBuffer {
        val buffer = ByteBuffer.allocate(256)
        for (i in -128..127) buffer.put(i.toByte())
        return buffer
    }

    private fun create16BitSawWave(): ByteBuffer {

        val buffer = ByteBuffer.allocate(65535)
        for (i in -Short.MIN_VALUE..Short.MAX_VALUE) buffer.putShort(i.toShort())
        return buffer
    }


    private fun create8BitSineWave(): ByteBuffer {
        val amp = 128 - 0.50001 // added epsilon to prevent rounding errors
        val period = amp * 8
        val half = amp * 4
        val periodF = period.toFloat()
        // minimum size I care to find with no gaps larger than 1 between values
        val buffer = ByteBuffer.allocate(1020)

        repeat(period.roundToInt()) { x ->
            val amp = if (x <= half) amp else amp + 1
            val v = round(sin(x / periodF * (PI * 2)) * amp)
            buffer.put(v.toInt().toByte())
        }
        return buffer
    }
    private fun create16BitSineWave(): ByteBuffer {
        val amp = 32768 - 0.50001 // added epsilon to prevent rounding errors
        val period = amp * 8
        val half = amp * 4
        val periodF = period.toFloat()
        // minimum size I care to find with no gaps larger than 1 between values
        val buffer = ByteBuffer.allocate(524280)
        repeat(period.roundToInt()) { x ->
            val amp = if (x <= half) amp else amp + 1
            val v = round(sin(x / periodF * (PI * 2)) * amp)
            buffer.putShort(v.toInt().toShort())
        }
        return buffer
    }
}