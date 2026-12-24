package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.nodes

import io.wispforest.owo.ui.container.FlowLayout
import io.wispforest.owo.ui.core.Sizing
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.INPUT_SIZE
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.components.FloatBox
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.components.Vector3fEditor
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.Flows
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.spacer
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.text
import net.thebrokenscript.brokencore.api.cutscene.nodes.TransformNode
import net.thebrokenscript.brokencore.api.dsl.green
import net.thebrokenscript.brokencore.api.dsl.red

class TransformNodeEditor(val transform: TransformNode) :
    FlowLayout(Sizing.content(), Sizing.content(), Algorithm.VERTICAL) {
    init {
        text("Position")
        spacer(1, 5)

        child(Vector3fEditor(transform.transform.position, transform::liveUpdate))

        spacer(1, 15)

        text("Rotation")
        spacer(1, 5)

        child(Flows.horizontal {
            text("Pitch:".red)
            spacer(3, 1)

            child(FloatBox(Sizing.fixed(INPUT_SIZE), transform.transform.rotation::pitch, transform::liveUpdate))
        })

        child(Flows.horizontal {
            text("Yaw: ".green)
            spacer(5, 1)

            child(FloatBox(Sizing.fixed(INPUT_SIZE), transform.transform.rotation::yaw, transform::liveUpdate))
        })
    }
}