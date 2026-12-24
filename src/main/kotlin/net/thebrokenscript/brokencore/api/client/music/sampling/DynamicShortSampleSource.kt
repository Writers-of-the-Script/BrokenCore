
package net.thebrokenscript.brokencore.api.client.music.sampling

import it.unimi.dsi.fastutil.shorts.ShortConsumer
import net.minecraft.client.sounds.FiniteAudioStream
import java.io.IOException
import java.nio.ByteBuffer

@Suppress("ControlFlowWithEmptyBody")
interface DynamicShortSampleSource : FiniteAudioStream {
    val chunkSize: Int

    @Throws(IOException::class)
    fun readChunk(output: ShortConsumer): Boolean


    override fun read(size: Int): ByteBuffer {
        val buffer = ChunkedSampleByteBufS(size + chunkSize)
        while (this.readChunk(buffer) && buffer.size < size) {}
        return buffer.get()
    }

    @Throws(IOException::class)
    override fun readAll() = throw IOException("Cannot readAll on dynamic source")
}