package net.thebrokenscript.brokencore.api.media.video

import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import org.slf4j.LoggerFactory

@SideOnly(Side.CLIENT)
class AudioClip(
    private val definition: VideoDefinition
) : VideoClip {

    companion object {
        private val LOGGER = LoggerFactory.getLogger("BrokenCore/audio")
    }

    override val startMs: Long = 0L
    override val durationMs: Long = definition.durationMs

    private var playing = false
    private var sound: SimpleSoundInstance? = null
    private var entered = false
    private var exited = false

    override val isLoadGate: Boolean = false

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

    override fun onEnter(screen: VideoScreen) {
        if (playing || !definition.audio) return

        val soundEvent = AudioResolver.get(definition.audioLocation)
            ?: run {
                LOGGER.warn(
                    "[BrokenCore] Missing cutscene audio sound {}",
                    definition.audioLocation
                )
                return
            }

        val instance = SimpleSoundInstance.forUI(
            soundEvent,
            1.0f,
            1.0f
        )

        // Populate class variable so stop() can reference it
        this.sound = instance
        Minecraft.getInstance().soundManager.play(instance)
        playing = true
    }

    override fun onExit(screen: VideoScreen) {
        stop()
    }

    override fun release() {
        stop()
    }

    private fun stop() {
        val instance = sound ?: return

        Minecraft.getInstance().soundManager.stop(instance)
        sound = null
        playing = false
    }
}