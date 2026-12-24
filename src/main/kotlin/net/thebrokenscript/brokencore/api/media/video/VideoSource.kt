package net.thebrokenscript.brokencore.api.media.video

import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.renderer.texture.DynamicTexture
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

@SideOnly(Side.CLIENT)
interface VideoSource {
    /** One decoded frame */
    data class DecodedFrame(val index: Int, val image: DynamicTexture.() -> Unit)

    /** Spin up the background decoder. Idempotent. */
    fun start()

    /**
     * The next decoded frame, or null if none is buffered yet.
     * The caller takes ownership of [DecodedFrame.image] and must close it.
     */
    fun poll(): Frame?

    /** True once at least one frame is buffered, or the decoder has finished (failed/empty). */
    val firstFrameReady: Boolean

    /** True once the decoder has emitted every frame and the queue is drained. */
    val isFinished: Boolean

    /** Stop decoding and free everything (thread, buffered images, I/O). Idempotent. */
    fun close()

    data class Frame(val index: Int, val image: NativeImage)
}
