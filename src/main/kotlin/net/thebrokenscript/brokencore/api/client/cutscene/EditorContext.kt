package net.thebrokenscript.brokencore.api.client.cutscene

import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.CutsceneEditorScreen
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows.CutsceneEditor
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows.InactiveEditor
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows.NodeEditor
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows.TrackEditor
import net.thebrokenscript.brokencore.api.cutscene.Cutscene
import java.util.*

object EditorContext {
    /**
     * The global instance of the node editor. Should never be constructed elsewhere.
     */
    val ui by lazy { CutsceneEditorScreen() }

    /**
     * The global instance of the inactive editor UI. Should never be constructed elsewhere.
     */
    val inactive by lazy { InactiveEditor() }

    var activeCutscene: Cutscene? = null
    var cutsceneEditor: CutsceneEditor? = null
    val trackEditors = mutableMapOf<UUID, TrackEditor>()
    val nodeEditors = mutableMapOf<UUID, NodeEditor>()

    fun reset() {
        activeCutscene = null
        cutsceneEditor = null
        trackEditors.clear()
        nodeEditors.clear()
    }
}