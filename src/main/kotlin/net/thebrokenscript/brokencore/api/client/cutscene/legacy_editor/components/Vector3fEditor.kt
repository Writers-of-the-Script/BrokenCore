package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.components

import io.wispforest.owo.ui.container.FlowLayout
import io.wispforest.owo.ui.core.Sizing
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.INPUT_SIZE
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.Flows
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.spacer
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.text
import net.thebrokenscript.brokencore.api.dsl.blue
import net.thebrokenscript.brokencore.api.dsl.green
import net.thebrokenscript.brokencore.api.dsl.red
import org.joml.Vector3f

class Vector3fEditor @JvmOverloads constructor(val vector: Vector3f, update: () -> Unit = {}) :
    FlowLayout(Sizing.content(), Sizing.content(), Algorithm.VERTICAL) {
    val updateCallbacks = mutableListOf(update)

    private fun triggerUpdate() {
        updateCallbacks.forEach { it() }
    }

    init {
        child(Flows.horizontal {
            text("X:".red)
            spacer(3, 1)
            child(FloatBox(Sizing.fixed(INPUT_SIZE), vector::x, ::triggerUpdate))
        })

        child(Flows.horizontal {
            text("Y:".green)
            spacer(3, 1)
            child(FloatBox(Sizing.fixed(INPUT_SIZE), vector::y, ::triggerUpdate))
        })

        child(Flows.horizontal {
            text("Z:".blue)
            spacer(3, 1)
            child(FloatBox(Sizing.fixed(INPUT_SIZE), vector::z, ::triggerUpdate))
        })
    }
}