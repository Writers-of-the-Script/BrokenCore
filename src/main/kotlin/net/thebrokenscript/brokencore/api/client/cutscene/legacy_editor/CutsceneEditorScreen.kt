package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor

import io.wispforest.owo.ui.base.BaseOwoScreen
import io.wispforest.owo.ui.container.Containers
import io.wispforest.owo.ui.container.FlowLayout
import io.wispforest.owo.ui.core.OwoUIAdapter
import io.wispforest.owo.ui.core.Surface
import net.thebrokenscript.brokencore.api.client.cutscene.EditorContext
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows.CutsceneEditor
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows.NodeEditor
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows.TrackEditor
import net.thebrokenscript.brokencore.api.cutscene.Cutscene
import net.thebrokenscript.brokencore.api.cutscene.CutsceneTrack
import java.util.*

class CutsceneEditorScreen internal constructor() : BaseOwoScreen<FlowLayout>() {
    lateinit var root: FlowLayout
        private set

    override fun createAdapter(): OwoUIAdapter<FlowLayout> = OwoUIAdapter.create(this, Containers::verticalFlow)

    @Suppress("UNCHECKED_CAST")
    override fun build(root: FlowLayout) {
        this.root = root

        root.surface(Surface.flat(0))
        root.child(EditorContext.inactive)
    }

    fun createNodeWindow(node: UUID, track: CutsceneTrack<*>) {
        val window = EditorContext.nodeEditors.computeIfAbsent(node) { NodeEditor(it, track) }

        if (!window.hasParent()) root.child(window)
    }

    fun createTrackWindow(track: CutsceneTrack<*>) {
        val window = EditorContext.trackEditors.computeIfAbsent(track.uuid) { TrackEditor(track) }

        if (!window.hasParent()) root.child(window)
    }

    fun createEditorWindow(cutscene: Cutscene) {
        val window = CutsceneEditor(cutscene)

        EditorContext.cutsceneEditor = window
        root.child(window)
    }

    fun setInactive() {
        root.clearChildren()
        root.child(EditorContext.inactive)
        EditorContext.reset()
    }

    override fun isPauseScreen() = false
}
