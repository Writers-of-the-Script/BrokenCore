
package net.thebrokenscript.brokencore.api.client.music.sampling

import it.unimi.dsi.fastutil.bytes.ByteConsumer
import net.minecraft.client.sounds.FiniteAudioStream
import java.io.IOException
import java.nio.ByteBuffer

@Suppress("ControlFlowWithEmptyBody")
interface DynamicByteSampleSource : FiniteAudioStream {
    val chunkSize: Int

    @Throws(IOException::class)
    fun readChunk(output: ByteConsumer): Boolean


    override fun read(size: Int): ByteBuffer {
        val buffer = ChunkedSampleByteBufB(size + chunkSize)
        while (this.readChunk(buffer) && buffer.size < size) {}
        return buffer.get()
    }

    @Throws(IOException::class)
    override fun readAll() = throw IOException("Cannot readAll on dynamic source")
}