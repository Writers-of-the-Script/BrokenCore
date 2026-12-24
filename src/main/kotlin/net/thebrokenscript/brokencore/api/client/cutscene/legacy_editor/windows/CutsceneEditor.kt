package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows

import com.google.gson.Gson
import io.wispforest.owo.ui.component.Components
import io.wispforest.owo.ui.container.FlowLayout
import io.wispforest.owo.ui.core.Sizing
import net.thebrokenscript.brokencore.api.client.cutscene.CutsceneHandler
import net.thebrokenscript.brokencore.api.client.cutscene.EditorContext
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.Flows
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.button
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.colored
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.space
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.spacer
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.text
import net.thebrokenscript.brokencore.api.cutscene.Cutscene
import net.thebrokenscript.brokencore.api.cutscene.CutsceneTrack
import net.thebrokenscript.brokencore.api.cutscene.nodes.CutsceneNodes
import net.thebrokenscript.brokencore.api.dsl.tryEncodeJson
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.bold
import net.thebrokenscript.brokencore.api.dsl.green
import net.thebrokenscript.brokencore.api.dsl.white
import java.util.*
import kotlin.collections.iterator

class CutsceneEditor(val cutscene: Cutscene) : EditorWindow() {
    val tracks = mutableMapOf<UUID, FlowLayout>()

    private lateinit var container: FlowLayout

    override fun FlowLayout.build() {
        container = this

        text("Cutscene Editor".bold)
        spacer(1, 15)

        child(Flows.horizontal {
            greenButton("Play", cutscene::play)
            space()
            yellowButton("Pause", cutscene::pause)
            space()
            redButton("Stop", cutscene::stop)
        })

        spacer(1, 15)

        child(Flows.horizontal {
            greenButton("Export") {
                val json = Gson().toJson(Cutscene.ENDEC.tryEncodeJson(cutscene))

                // TODO: Better way of showing the feedback of it being exported
                // TODO: Export to JSON file
                MC.keyboardHandler.clipboard = json
            }

            space()

            redButton("Delete") {
                EditorContext.reset()
                CutsceneHandler.loaded.remove(cutscene.uuid)
                EditorContext.ui.setInactive()
            }
        })

        spacer(1, 15)

        child(Flows.horizontal {
            val dropdown = Components.dropdown(Sizing.fixed(80))

            dropdown.text("+ Add Track".green)

            for ((_, ty) in CutsceneNodes.TYPES) {
                dropdown.button(ty.name) {
                    val track = CutsceneTrack(UUID.randomUUID(), ty)

                    cutscene.tracks.add(track)
                    EditorContext.ui.createTrackWindow(track)
                    this@build.createTrackUI(track)
                }
            }

            child(dropdown)
        })

        spacer(1, 10)

        for (track in cutscene.tracks) {
            createTrackUI(track)
        }

        if (cutscene.tracks.isEmpty()) {
            text("No animation tracks")
        }
    }

    private fun FlowLayout.createTrackUI(track: CutsceneTrack<*>) {
        val ui = Flows.vertical {
            spacer(1, 5)

            child(Flows.horizontal {
                button(track.type.name.white) {
                    EditorContext.ui.createTrackWindow(track)
                }.colored(0xFF004444, 0xFF006666, 0xFF002222)

                space(3)

                button("x".white) {
                    cutscene.tracks.remove(track)
                    this@vertical.remove()
                }.colored(0xFF880000, 0xFFAA0000, 0xFF220000)
            })
        }

        tracks[track.uuid] = ui
        child(ui)
    }

    fun refreshTracks() {
        tracks.values.forEach { it.remove() }
        tracks.clear()

        for (uuid in cutscene.tracks) {
            container.createTrackUI(uuid)
        }
    }
}
