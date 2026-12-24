package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows

import io.wispforest.owo.ui.container.FlowLayout
import net.thebrokenscript.brokencore.api.client.cutscene.CutsceneHandler
import net.thebrokenscript.brokencore.api.client.cutscene.EditorContext
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.space
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.spacer
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.text
import net.thebrokenscript.brokencore.api.cutscene.Cutscene
import net.thebrokenscript.brokencore.api.dsl.tryDecodeJsonString
import net.thebrokenscript.brokencore.api.dsl.MC

class InactiveEditor internal constructor() : EditorWindow() {
    override fun FlowLayout.build() {
        text("Uh oh! No active cutscene!")
        spacer(1, 15)

        greenButton("+ Create") {
            val cutscene = Cutscene()

            EditorContext.reset()
            EditorContext.activeCutscene = cutscene
            CutsceneHandler.loaded.putIfAbsent(cutscene.uuid, cutscene)
            EditorContext.ui.createEditorWindow(cutscene)
            this@InactiveEditor.remove()
        }

        space()

        yellowButton("Import") {
            val data = MC.keyboardHandler.clipboard

            if (data.isEmpty() || data.isBlank()) {
                // TODO: Show a popup or something
                println("Clipboard is empty!")
                return@yellowButton
            }

            val cutscene = Cutscene.ENDEC.tryDecodeJsonString(data)

            if (cutscene == null) {
                // TODO: Show a popup with the error
                return@yellowButton
            }

            EditorContext.reset()
            EditorContext.activeCutscene = cutscene
            CutsceneHandler.loaded.putIfAbsent(cutscene.uuid, cutscene)
            EditorContext.ui.createEditorWindow(cutscene)
            this@InactiveEditor.remove()
        }
    }
}