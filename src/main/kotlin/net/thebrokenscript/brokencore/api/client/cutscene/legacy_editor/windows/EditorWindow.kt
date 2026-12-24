package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.windows

import io.wispforest.owo.ui.component.ButtonComponent
import io.wispforest.owo.ui.container.DraggableContainer
import io.wispforest.owo.ui.container.FlowLayout
import io.wispforest.owo.ui.core.Insets
import io.wispforest.owo.ui.core.ParentComponent
import io.wispforest.owo.ui.core.Positioning
import io.wispforest.owo.ui.core.Sizing
import io.wispforest.owo.ui.core.Surface
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.Flows
import net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util.simpleButton
import net.thebrokenscript.brokencore.api.dsl.white

abstract class EditorWindow : DraggableContainer<FlowLayout>(Sizing.content(), Sizing.content(), Flows.vertical {}) {
    private var didInit = false

    abstract fun FlowLayout.build()

    init {
        padding(Insets.none())
        surface(Surface.flat(0xFF333333.toInt()))
        positioning(Positioning.absolute(0, 0))
    }

    override fun mount(parent: ParentComponent?, x: Int, y: Int) {
        super.mount(parent, x, y)

        if (!didInit) {
            rerender()
            didInit = true
        }
    }

    protected fun FlowLayout.greenButton(text: String, callback: () -> Unit) {
        simpleButton(text.white, callback).apply {
            renderer(
                ButtonComponent.Renderer.flat(
                    0xFF008800.toInt(), 0xFF00AA00.toInt(), 0xFF002200.toInt()
                )
            )
        }
    }

    protected fun FlowLayout.yellowButton(text: String, callback: () -> Unit) {
        simpleButton(text.white, callback).apply {
            renderer(
                ButtonComponent.Renderer.flat(
                    0xFF888800.toInt(), 0xFFAAAA00.toInt(), 0xFF222200.toInt()
                )
            )
        }
    }

    protected fun FlowLayout.redButton(text: String, callback: () -> Unit) {
        simpleButton(text.white, callback).apply {
            renderer(
                ButtonComponent.Renderer.flat(
                    0xFF880000.toInt(), 0xFFAA0000.toInt(), 0xFF220000.toInt()
                )
            )
        }
    }

    protected fun rerender() {
        child(Flows.vertical {
            padding(Insets.of(10))
            surface(Surface.flat(0xFF111111.toInt()))
            build()
        })
    }
}
