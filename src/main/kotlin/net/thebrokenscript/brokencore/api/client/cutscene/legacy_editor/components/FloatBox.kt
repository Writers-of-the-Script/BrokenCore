package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.components

import io.wispforest.owo.ui.core.Sizing
import kotlin.reflect.KMutableProperty0

open class FloatBox(
    horizontalSizing: Sizing,
    field: KMutableProperty0<Float>? = null,
    update: () -> Unit = {}
) : NumberBox<Float>(horizontalSizing, field, update) {
    override val zero: Float = 0f
    override fun parse(value: String): Float? = value.toFloatOrNull()
}
