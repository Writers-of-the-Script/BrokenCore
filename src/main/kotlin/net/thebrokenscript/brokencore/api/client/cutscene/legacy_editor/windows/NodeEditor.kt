package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows

import io.wispforest.owo.ui.container.FlowLayout
import io.wispforest.owo.ui.core.Sizing
import net.thebrokenscript.brokencore.api.client.cutscene.EditorContext
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.INPUT_SIZE
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.components.IntBox
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.Flows
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.space
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.spacer
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.text
import net.thebrokenscript.brokencore.api.cutscene.CutsceneTrack
import net.thebrokenscript.brokencore.api.cutscene.nodes.CutsceneNode
import net.thebrokenscript.brokencore.api.dsl.bold
import net.thebrokenscript.brokencore.api.dsl.gold
import net.thebrokenscript.brokencore.api.dsl.plus
import net.thebrokenscript.brokencore.api.dsl.void
import java.util.*

class NodeEditor(val uuid: UUID, val track: CutsceneTrack<*>) : EditorWindow() {
    val trackId get() = track.uuid
    val node get() = track.nodes[uuid]!!
    val time get() = track.timeline.getKey(uuid)!!

    @Suppress("UNCHECKED_CAST")
    override fun FlowLayout.build() = child(Flows.verticalScroll(Sizing.fixed(250)) {
        child(Flows.horizontal {
            text(node.type.name.bold + " Node Editor".bold)
            space(3)

            redButton("x") {
                this@NodeEditor.remove()
            }
        })

        spacer(1, 15)

        child(Flows.horizontal {
            yellowButton("Duplicate") {
                val copy = node.copy()
                val id = (track as CutsceneTrack<CutsceneNode>).append(copy)

                EditorContext.trackEditors[trackId]?.refreshNodes()
                EditorContext.ui.createNodeWindow(id, track)
            }

            space()

            redButton("Delete") {
                track.nodes.remove(uuid)
                track.timeline.remove(time)
                EditorContext.trackEditors[trackId]?.nodes?.remove(uuid)?.remove()
                this@NodeEditor.remove()
            }
        })

        spacer(1, 15)

        child(Flows.horizontal {
            text("Time".gold)
            spacer(3, 1)

            child(IntBox(Sizing.fixed(INPUT_SIZE)).apply {
                numValue = time

                changeCallback = {
                    track.timeline.remove(time)
                    track.timeline[it] = uuid

                    EditorContext.trackEditors[trackId]?.refreshNodes()
                }
            })
        })

        spacer(1, 15)

        child(node.createUI())
    }).void()
}