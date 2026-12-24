package net.thebrokenscript.brokencore.api.media.video

import net.minecraft.client.gui.GuiGraphics
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

@SideOnly(Side.CLIENT)
interface VideoClip {
    val startMs: Long
    val durationMs: Long
    val endMs: Long get() = startMs + durationMs

    /**
     * Begin loading heavy resources before the playhead starts.
     * Called every frame during the screen's loading gate. Must be idempotent.
     */
    fun prebuffer(screen: VideoScreen) {}

    /** Whether the screen's opening black gate should wait on this clip. */
    val isLoadGate: Boolean get() = false

    /** For a [isLoadGate] clip: has its first resource finished loading? */
    val isLoadGateReady: Boolean get() = true

    /** Fired once when the playhead reaches [startMs]. */
    fun onEnter(screen: VideoScreen) {}

    /**
     * Called every frame while active
     */
    fun preRender(screen: VideoScreen, localMs: Long, progress: Float) {}

    /**
     * Drawn every frame while active.
     * @param localMs ms since this clip started (>= 0)
     * @param progress localMs/durationMs clamped to [0,1] (1 for cues)
     * @param partialTick render partial tick
     */
    fun render(g: GuiGraphics, screen: VideoScreen, localMs: Long, progress: Float, partialTick: Float) {}

    /** Fired once when the playhead passes [endMs]. */
    fun onExit(screen: VideoScreen) {}

    /** Hard cleanup — always invoked at teardown. Must be idempotent. */
    fun release() {}

    fun checkLifecycle(elapsedMs: Long, screen: VideoScreen)
}