package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.util

import io.wispforest.owo.ui.component.ButtonComponent
import io.wispforest.owo.ui.component.Components
import io.wispforest.owo.ui.component.LabelComponent
import io.wispforest.owo.ui.container.Containers
import io.wispforest.owo.ui.container.DraggableContainer
import io.wispforest.owo.ui.container.FlowLayout
import io.wispforest.owo.ui.container.ScrollContainer
import io.wispforest.owo.ui.core.*
import net.thebrokenscript.brokencore.api.dsl.c
import net.thebrokenscript.brokencore.api.dsl.void
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly

typealias Text = net.minecraft.network.chat.Component

@SideOnly(Side.CLIENT)
val <C : Component> C.draggable: DraggableContainer<C>
    get() = Containers.draggable(
        Sizing.content(), Sizing.content(), this
    )

@SideOnly(Side.CLIENT)
fun FlowLayout.simpleButton(
    text: Text, callback: () -> Unit, config: ButtonComponent.() -> Unit = {}
): ButtonComponent = Components.button(text) { callback() }.apply(config).also(::child)

@SideOnly(Side.CLIENT)
fun FlowLayout.button(
    text: Text, callback: ButtonComponent.() -> Unit
): ButtonComponent = Components.button(text, callback).also(::child)

@SideOnly(Side.CLIENT)
fun FlowLayout.button(
    text: Text, callback: ButtonComponent.() -> Unit, config: ButtonComponent.() -> Unit
): ButtonComponent = Components.button(text, callback).apply(config).also(::child)

@SideOnly(Side.CLIENT)
fun FlowLayout.text(text: Text): LabelComponent = Components.label(text).also(::child)
@SideOnly(Side.CLIENT)
fun FlowLayout.text(text: String): LabelComponent = Components.label(text.c).also(::child)

@SideOnly(Side.CLIENT)
fun FlowLayout.space(count: Int = 1) = text(" ".repeat(count)).void()

@SideOnly(Side.CLIENT)
fun FlowLayout.spacer(x: Int, y: Int) =
    child(Components.box(Sizing.fixed(x), Sizing.fixed(y)).color(Color.ofArgb(0))).void()

@SideOnly(Side.CLIENT)
fun ButtonComponent.colored(normal: Long, hover: Long, disabled: Long): ButtonComponent = renderer(
    ButtonComponent.Renderer.flat(
        normal.toInt(), hover.toInt(), disabled.toInt()
    )
)

@SideOnly(Side.CLIENT)
object Flows {
    fun vertical(func: FlowLayout.() -> Unit): FlowLayout =
        Containers.verticalFlow(Sizing.content(), Sizing.content()).apply {
            verticalAlignment(VerticalAlignment.CENTER)
            horizontalAlignment(HorizontalAlignment.LEFT)
        }.apply(func)

    fun horizontal(func: FlowLayout.() -> Unit): FlowLayout =
        Containers.horizontalFlow(Sizing.content(), Sizing.content()).apply {
            verticalAlignment(VerticalAlignment.CENTER)
            horizontalAlignment(HorizontalAlignment.LEFT)
        }.apply(func)

    fun verticalScroll(size: Sizing, func: FlowLayout.() -> Unit): ScrollContainer<FlowLayout> =
        Containers.verticalScroll(Sizing.content(), size, vertical(func).apply {
            padding(padding().get().add(0, 0, 0, 8))
        }).apply {
            scrollbar(ScrollContainer.Scrollbar.flat(Color.ofArgb(0x88FFFFFF.toInt())))
        }
}
