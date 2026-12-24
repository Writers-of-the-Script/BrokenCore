package net.thebrokenscript.brokencore.api.client.music.sampling

import com.google.common.collect.Lists
import it.unimi.dsi.fastutil.bytes.ByteConsumer
import it.unimi.dsi.fastutil.floats.FloatConsumer
import it.unimi.dsi.fastutil.shorts.ShortConsumer
import net.minecraft.util.Mth
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import org.lwjgl.BufferUtils
import java.nio.ByteBuffer
import java.util.*


@OnlyIn(Dist.CLIENT)
class ChunkedSampleByteBufB(bufferSize: Int) : ByteConsumer {
    private val buffers: MutableList<ByteBuffer?> = Lists.newArrayList()
    private val bufferSize: Int = (bufferSize + 1) and -2
    private var byteCount = 0
    private var currentBuffer: ByteBuffer
    val size get() = byteCount

    init {
        currentBuffer = BufferUtils.createByteBuffer(bufferSize)
    }
    override fun accept(t: Byte) {
        if (currentBuffer.remaining() == 0) {
            currentBuffer.flip()
            buffers.add(currentBuffer)
            currentBuffer = BufferUtils.createByteBuffer(bufferSize)
        }
        currentBuffer.put(t)
        byteCount++
    }

    fun get(): ByteBuffer {
        currentBuffer.flip()
        if (buffers.isEmpty()) {
            return currentBuffer
        } else {
            val bytebuffer = BufferUtils.createByteBuffer(byteCount)
            Objects.requireNonNull(bytebuffer)
            buffers.forEach(bytebuffer::put)
            bytebuffer.put(currentBuffer)
            bytebuffer.flip()
            return bytebuffer
        }
    }
}

@OnlyIn(Dist.CLIENT)
class ChunkedSampleByteBufS(bufferSize: Int) : ShortConsumer {
    private val buffers: MutableList<ByteBuffer?> = Lists.newArrayList()
    private val bufferSize: Int = (bufferSize * 2 + 1) and -2
    private var byteCount = 0
    private var currentBuffer: ByteBuffer
    val size get() = byteCount
    init {
        currentBuffer = BufferUtils.createByteBuffer(bufferSize)
    }
    override fun accept(t: Short) {
        if (currentBuffer.remaining() == 0) {
            currentBuffer.flip()
            buffers.add(currentBuffer)
            currentBuffer = BufferUtils.createByteBuffer(bufferSize)
        }
        currentBuffer.putShort(t)
        byteCount += 2
    }

    fun get(): ByteBuffer {
        currentBuffer.flip()
        if (buffers.isEmpty()) {
            return currentBuffer
        } else {
            val bytebuffer = BufferUtils.createByteBuffer(byteCount)
            Objects.requireNonNull(bytebuffer)
            buffers.forEach(bytebuffer::put)
            bytebuffer.put(currentBuffer)
            bytebuffer.flip()
            return bytebuffer
        }
    }


}