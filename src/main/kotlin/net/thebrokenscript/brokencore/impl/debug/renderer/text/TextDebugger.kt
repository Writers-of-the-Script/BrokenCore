package net.thebrokenscript.brokencore.impl.debug.renderer.text

import net.minecraft.world.entity.Entity
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptionGroup
import net.thebrokenscript.brokencore.impl.debug.config.DebugTextOption
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.renderer.DebugRenderer

@Suppress("SameParameterValue")
abstract class TextDebugger<E : Entity, T>(group: DebugOptionGroup) : DebugRenderer(group) {
    private val texts = mutableListOf<DebugTextEntry<E, T>>()

    protected fun textLine(
        option: DebugTextOption,
        color: (E, T, String) -> Int = { _, _, _ -> 0xFFFFFFFF.toInt() },
        scale: Float = 0.32f,
        getter: (E, T) -> String?,
    ) = DebugTextEntry(this, option, color, scale) { a, b ->
        getter(a, b)?.let { listOf(it) }
    }.also(texts::add)

    protected fun text(
        option: DebugTextOption,
        color: (E, T, String) -> Int = { _, _, _ -> 0xFFFFFFFF.toInt() },
        scale: Float = 0.32f,
        getter: (E, T) -> Iterable<String>?,
    ) = DebugTextEntry(this, option, color, scale, getter).also(texts::add)

    protected fun textLine(
        option: DebugTextOption,
        color: Int,
        scale: Float = 0.32f,
        getter: (E, T) -> String?,
    ) = DebugTextEntry(this, option, { _, _, _ -> color }, scale) { a, b ->
        getter(a, b)?.let { listOf(it) }
    }.also(texts::add)

    protected fun text(
        option: DebugTextOption,
        color: Int,
        scale: Float = 0.32f,
        getter: (E, T) -> Iterable<String>?,
    ) = DebugTextEntry(this, option, { _, _, _ -> color }, scale, getter).also(texts::add)

    abstract fun isSelected(entity: E): Boolean

    fun renderTexts(entity: E, data: T, row: Int = 0) {
        var row = row

        if (isSelected(entity)) {
            for (text in texts) {
                if (!text.enabledForSelected) continue

                text.getter(entity, data)?.let {
                    for (line in it) {
                        Gizmos.billboardTextOverMob(entity, row, line, text.color(entity, data, line), text.scale)
                        row++
                    }
                }
            }
        } else {
            for (text in texts) {
                if (!text.enabledForAll) continue

                text.getter(entity, data)?.let {
                    for (line in it) {
                        Gizmos.billboardTextOverMob(entity, row, line, text.color(entity, data, line), text.scale)
                        row++
                    }
                }
            }
        }
    }
}
