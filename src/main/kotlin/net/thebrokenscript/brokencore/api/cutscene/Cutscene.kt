package net.thebrokenscript.brokencore.api.cutscene

import io.wispforest.endec.Endec
import io.wispforest.endec.impl.StructEndecBuilder
import net.thebrokenscript.brokencore.api.client.event.RenderEvents
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.api.util.serde.ExtraEndecs
import java.util.*

class Cutscene(
    val uuid: UUID = UUID.randomUUID(), val tracks: MutableList<CutsceneTrack<*>> = mutableListOf()
) {
    var time = 0f
    var playing = false

    private var wasPlaying = false

    val duration get() = tracks.maxOfOrNull { it.duration } ?: 0

    fun play() {
        playing = true
    }

    fun pause() {
        playing = false
    }

    fun stop() {
        playing = false
        time = 0f
    }

    @SideOnly(Side.CLIENT)
    fun render(event: RenderEvents.LevelStageData, delta: Float) {
        if (wasPlaying && !playing) {
            tracks.forEach { it.cleanup() }
            wasPlaying = false
        }

        if (!playing) return

        if (!wasPlaying) {
            tracks.forEach { it.setup() }
            wasPlaying = true
        }

        time += delta

        if (time > duration.toFloat()) {
            time = 0f
        }

        for (track in tracks) {
            track.renderPlaying(event, time)
        }
    }

    companion object {
        val ENDEC: Endec<Cutscene> = StructEndecBuilder.of(
            ExtraEndecs.UUID_ENDEC.fieldOf("uuid", Cutscene::uuid),
            CutsceneTrack.ENDEC
                .listOf()
                .xmap({ it.toMutableList() }, { it.toList() })
                .fieldOf("tracks", Cutscene::tracks),
            ::Cutscene
        )
    }
}
