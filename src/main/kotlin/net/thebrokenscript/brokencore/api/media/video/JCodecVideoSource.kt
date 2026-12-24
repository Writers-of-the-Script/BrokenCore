package net.thebrokenscript.brokencore.api.media.video

import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import org.jcodec.api.FrameGrab
import org.jcodec.common.io.ByteBufferSeekableByteChannel
import org.jcodec.common.model.ColorSpace
import org.jcodec.common.model.Picture
import org.jcodec.scale.ColorUtil
import org.jcodec.scale.Transform
import org.slf4j.LoggerFactory
import java.nio.ByteBuffer
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit

@SideOnly(Side.CLIENT)
class JCodecVideoSource(private val resource: ResourceLocation) : VideoSource {

    private data class PendingFrame(val pts: Double, val image: NativeImage)

    private val queue = ArrayBlockingQueue<VideoSource.Frame>(BUFFER_FRAMES)

    @Volatile private var running = false
    @Volatile private var finished = false
    private var thread: Thread? = null

    // Decoder-thread scratch space
    private var transform: Transform? = null
    private var rgbScratch: Picture? = null

    override fun start() {
        if (running) return
        running = true
        thread = Thread(::decodeLoop, "brokencore-cutscene-decoder").also {
            it.isDaemon = true
            it.start()
        }
    }

    private fun decodeLoop() {
        val bytes: ByteArray = try {
            Minecraft.getInstance().resourceManager.open(resource).use { it.readBytes() }
        } catch (e: Exception) {
            LOGGER.error("[BrokenCore] Cutscene: failed to read video {}", resource, e)
            finished = true
            return
        }

        val channel = ByteBufferSeekableByteChannel.readFromByteBuffer(ByteBuffer.wrap(bytes))
        val reorderBuffer = mutableListOf<PendingFrame>()

        try {
            val grab = FrameGrab.createFrameGrab(channel)
            val maxReorderDepth = 8
            var outIndex = 0

            while (running) {
                val frameMeta = grab.nativeFrameWithMetadata ?: break
                val pic = frameMeta.picture
                val pts = frameMeta.timestamp

                if (!running) break

                val img = toNativeImage(pic)
                reorderBuffer.add(PendingFrame(pts, img))

                if (reorderBuffer.size > maxReorderDepth) {
                    reorderBuffer.sortBy { it.pts }
                    val oldest = reorderBuffer.removeAt(0)
                    emitFrame(VideoSource.Frame(outIndex++, oldest.image))
                }
            }

            // Drain reorder buffer on EOF
            reorderBuffer.sortBy { it.pts }
            while (reorderBuffer.isNotEmpty() && running) {
                val pending = reorderBuffer.removeAt(0)
                emitFrame(VideoSource.Frame(outIndex++, pending.image))
            }

        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
        } catch (t: Throwable) {
            LOGGER.error("[BrokenCore] Cutscene: decode failed for {}", resource, t)
        } finally {
            finished = true
            val _ = runCatching { channel.close() }

            // Clean up remaining unhanded images
            for ((_, image) in reorderBuffer) {
                image.close()
            }
            reorderBuffer.clear()
        }
    }

    private fun emitFrame(frame: VideoSource.Frame) {
        var handed = false
        try {
            while (running && !(queue.offer(frame, 50, TimeUnit.MILLISECONDS).also { handed = it })) {
                // Keep waiting for queue capacity until stopped
            }
        } finally {
            if (!handed) frame.image.close()
        }
    }

    /**
     * Converts YUV [Picture] -> opaque RGBA [NativeImage].
     * NativeImage RGBA is stored as ABGR in memory (0xAABBGGRR).
     */
    private fun toNativeImage(pic: Picture): NativeImage {
        val w = pic.width
        val h = pic.height

        if (transform == null) {
            transform = ColorUtil.getTransform(pic.color, ColorSpace.RGB)
            rgbScratch = Picture.create(w, h, ColorSpace.RGB)
        }

        transform!!.transform(pic, rgbScratch)
        val data = rgbScratch!!.getPlaneData(0)
        val img = NativeImage(w, h, false)

        var p = 0
        for (y in 0 until h) {
            for (x in 0 until w) {
                val r = (data[p++].toInt() + 128).coerceIn(0, 255)
                val g = (data[p++].toInt() + 128).coerceIn(0, 255)
                val b = (data[p++].toInt() + 128).coerceIn(0, 255)

                img.setPixelRGBA(x, y, (0xFF shl 24) or (b shl 16) or (g shl 8) or r)
            }
        }
        return img
    }

    override fun poll(): VideoSource.Frame? = queue.poll()

    override val firstFrameReady: Boolean
        get() = queue.size >= 3 || finished

    override val isFinished: Boolean
        get() = finished && queue.isEmpty()

    override fun close() {
        running = false
        thread?.let {
            it.interrupt()
            try { it.join(500) } catch (e: InterruptedException) { Thread.currentThread().interrupt() }
        }
        var f: VideoSource.Frame?
        while (queue.poll().also { f = it } != null) f!!.image.close()
    }

    companion object {
        private val LOGGER = LoggerFactory.getLogger("BrokenCore/Cutscene")
        private const val BUFFER_FRAMES = 8
    }
}