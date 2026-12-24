package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows

import io.wispforest.owo.ui.container.FlowLayout
import net.thebrokenscript.brokencore.api.client.cutscene.EditorContext
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.Flows
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.button
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.colored
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.space
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.spacer
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.text
import net.thebrokenscript.brokencore.api.cutscene.CutsceneTrack
import net.thebrokenscript.brokencore.api.dsl.bold
import net.thebrokenscript.brokencore.api.dsl.darkGreen
import net.thebrokenscript.brokencore.api.dsl.plus
import java.util.*
import kotlin.collections.iterator

class TrackEditor(val track: CutsceneTrack<*>) : EditorWindow() {
    val nodes = mutableMapOf<UUID, FlowLayout>()

    private lateinit var container: FlowLayout

    override fun FlowLayout.build() {
        container = this

        val cur = EditorContext.activeCutscene ?: return

        child(Flows.horizontal {
            text(track.type.name.bold + " Track Editor".bold)
            space(4)

            redButton("x") {
                for (node in track.nodes) {
                    EditorContext.nodeEditors[node.key]?.remove()
                }

                this@TrackEditor.remove()
            }
        })

        spacer(1, 15)

        child(Flows.horizontal {
            yellowButton("Duplicate") {
                val new = track.duplicate()

                cur.tracks.add(new)
                EditorContext.cutsceneEditor?.refreshTracks()
                EditorContext.ui.createTrackWindow(new)
            }

            space()

            redButton("Delete") {
                cur.tracks.remove(track)
                EditorContext.cutsceneEditor?.tracks?.remove(track.uuid)?.remove()
                EditorContext.trackEditors.remove(track.uuid)
                this@TrackEditor.remove()
            }
        })

        spacer(1, 15)

        greenButton("Add Node") {
            val node = track.addNode().first

            this@build.createNodeUI(node)
        }

        spacer(1, 10)

        for (uuid in track.timeline.values) {
            createNodeUI(uuid)
        }
    }

    private fun FlowLayout.createNodeUI(uuid: UUID) {
        val time = track.timeline.getKey(uuid)!!
        var secs = time / 20
        var mins = secs.floorDiv(60)
        secs -= mins * 60
        val hrs = mins.floorDiv(60)
        mins -= hrs * 60
        val remaining = time - secs * 20 - mins * 60 * 20 - hrs * 60 * 60 * 20

        val secsStr = secs.toString().padStart(2, '0')
        val minsStr = mins.toString().padStart(2, '0')
        val hrsStr = hrs.toString().padStart(2, '0')
        val remStr = "%.2f".format((remaining / 20f)).split(".").last()

        val node = Flows.vertical {
            spacer(1, 5)

            child(Flows.horizontal {
                button("$hrsStr:$minsStr:$secsStr.$remStr".darkGreen) {
                    EditorContext.ui.createNodeWindow(uuid, track)
                }.colored(0xFF004444, 0xFF006666, 0xFF002222)

                space(3)

                redButton("x") {
                    track.timeline.remove(time)
                    track.nodes.remove(uuid)

                    EditorContext.nodeEditors.remove(uuid)?.remove()
                    this@vertical.remove()
                }
            })
        }

        nodes[uuid] = node
        child(node)
    }

    fun refreshNodes() {
        nodes.values.forEach { it.remove() }
        nodes.clear()

        for (uuid in track.timeline.values) {
            container.createNodeUI(uuid)
        }
    }
}