package net.thebrokenscript.brokencore.api.media.video

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

@SideOnly(Side.CLIENT)
class VideoScreen(
    private val definition: VideoDefinition,
    private val clips: List<VideoClip>,
    private val skippable: Boolean,
    private val onFinished: () -> Unit,
) : Screen(Component.empty()) {

    private var startTimeNanos: Long = -1L
    private var elapsedMs: Long = 0L
    private var loading = true
    private var finished = false

    override fun init() {
        clips.forEach { it.prebuffer(this) }
    }

    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
        if (finished) return

        // Black background
        graphics.fill(0, 0, width, height, 0xFF000000.toInt())

        // Loading gate — hold until required initial frames are buffered
        if (loading) {
            val allReady = clips.none { it.isLoadGate && !it.isLoadGateReady }
            if (!allReady) {
                clips.forEach { it.prebuffer(this) }
                return
            }
            loading = false
            startTimeNanos = System.nanoTime()
        }

        val nowNanos = System.nanoTime()
        elapsedMs = (nowNanos - startTimeNanos) / 1_000_000L

        if (elapsedMs >= definition.durationMs) {
            finish()
            return
        }

        for (clip in clips) {
            val local = elapsedMs - clip.startMs
            if (local < 0 || elapsedMs > clip.endMs) continue
            val progress = if (clip.durationMs > 0) (local / clip.durationMs.toFloat()).coerceIn(0f, 1f) else 1f
            clip.preRender(this, local, progress)
        }

        for (clip in clips) {
            val local = elapsedMs - clip.startMs

            clip.checkLifecycle(elapsedMs, this)

            if (local < 0 || elapsedMs > clip.endMs) continue
            val progress = if (clip.durationMs > 0) (local / clip.durationMs.toFloat()).coerceIn(0f, 1f) else 1f
            clip.render(graphics, this, local, progress, partialTick)
        }

        if (skippable) {
            val msg = Component.literal("Click or press ESC to skip")
            val msgW = font.width(msg)
            graphics.drawString(font, msg, width - msgW - 8, height - font.lineHeight - 8, 0xAAFFFFFF.toInt())
        }
    }

    private fun finish() {
        if (finished) return
        finished = true
        clips.forEach { it.release() }
        onFinished()
        onClose()
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (skippable) { finish(); return true }
        return false
    }

    override fun shouldCloseOnEsc() = skippable

    override fun onClose() {
        if (!finished) finish()
        super.onClose()
    }

    override fun removed() {
        clips.forEach { it.release() }
    }

    override fun isPauseScreen() = false
}
