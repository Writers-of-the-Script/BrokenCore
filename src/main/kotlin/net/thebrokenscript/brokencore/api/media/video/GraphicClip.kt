package net.thebrokenscript.brokencore.api.media.video

import com.mojang.blaze3d.platform.NativeImage
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.texture.DynamicTexture
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import java.util.concurrent.atomic.AtomicInteger

@SideOnly(Side.CLIENT)
class GraphicClip(
    private val definition: VideoDefinition,
) : VideoClip {

    override val startMs: Long = 0L
    override val durationMs: Long = definition.durationMs

    private val texId = BCApi.id("cutscene_video_${UID.getAndIncrement()}")

    private var source: VideoSource? = null
    private var texture: DynamicTexture? = null
    private var hasTexture = false
    private var srcW = 0
    private var srcH = 0
    private var shownIndex = -1
    private var eofReached = false
    private var released = false

    private var entered = false
    private var exited = false

    override val isLoadGate: Boolean = true
    override val isLoadGateReady: Boolean
        get() = source?.firstFrameReady == true

    override fun checkLifecycle(elapsedMs: Long, screen: VideoScreen) {
        if (!entered && elapsedMs >= startMs) {
            entered = true
            onEnter(screen)
        }
        if (!exited && elapsedMs >= endMs) {
            exited = true
            onExit(screen)
        }
    }

    override fun prebuffer(screen: VideoScreen) {
        if (source == null && !released) {
            source = JCodecVideoSource(definition.video).also { it.start() }
        }
    }

    override fun onEnter(screen: VideoScreen) = prebuffer(screen)

    override fun render(g: GuiGraphics, screen: VideoScreen, localMs: Long, progress: Float, partialTick: Float) {
        val src = source ?: return

        if (!eofReached) {
            val targetIndex = (localMs / 1000.0 * definition.fps).toInt()
            var newest: NativeImage? = null

            while (shownIndex < targetIndex) {
                val f = src.poll() ?: break
                newest?.close()
                newest = f.image
                shownIndex++
            }

            newest?.let { upload(it) }
            if (src.isFinished) eofReached = true
        }

        if (!hasTexture) return

        val alpha = fadeAlpha(localMs)
        if (alpha <= 0.001f) return

        val scale = minOf(screen.width.toFloat() / srcW, screen.height.toFloat() / srcH)
        val w = (srcW * scale).toInt()
        val h = (srcH * scale).toInt()
        val x = (screen.width - w) / 2
        val y = (screen.height - h) / 2

        // Direct GuiGraphics tinting without manual RenderSystem overrides
        g.setColor(1f, 1f, 1f, alpha)
        g.blit(texId, x, y, w, h, 0f, 0f, srcW, srcH, srcW, srcH)
        g.setColor(1f, 1f, 1f, 1f)
    }

    private fun fadeAlpha(localMs: Long): Float {
        val fadeIn = if (definition.fadeInMs > 0)
            (localMs / definition.fadeInMs.toFloat()).coerceIn(0f, 1f) else 1f
        val fadeOut = if (definition.fadeOutMs > 0 && definition.durationMs > 0) {
            val remaining = definition.durationMs - localMs
            (remaining / definition.fadeOutMs.toFloat()).coerceIn(0f, 1f)
        } else 1f
        return minOf(fadeIn, fadeOut)
    }

    private fun upload(img: NativeImage) {
        if (!hasTexture) {
            srcW = img.width
            srcH = img.height
            texture = DynamicTexture(img).also {
                it.setFilter(true, false) // Bilinear filtering
                Minecraft.getInstance().textureManager.register(texId, it)
            }
            hasTexture = true
            return
        }
        val px = texture?.pixels
        if (px != null && px.width == img.width && px.height == img.height) {
            px.copyFrom(img)
            texture?.upload()
        }
        img.close()
    }

    override fun onExit(screen: VideoScreen) = release()

    override fun release() {
        if (released) return
        released = true
        source?.close()
        source = null
        if (hasTexture) {
            Minecraft.getInstance().textureManager.release(texId)
            hasTexture = false
            texture = null
        }
    }

    companion object {
        private val UID = AtomicInteger()
    }
}
