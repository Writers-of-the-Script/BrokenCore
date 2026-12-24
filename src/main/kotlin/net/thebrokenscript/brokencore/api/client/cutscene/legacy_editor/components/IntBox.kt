package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.components

import io.wispforest.owo.ui.core.Sizing
import kotlin.reflect.KMutableProperty0

open class IntBox(
    horizontalSizing: Sizing,
    field: KMutableProperty0<Int>? = null,
    update: () -> Unit = {}
) : NumberBox<Int>(horizontalSizing, field, update) {
    override val zero: Int = 0
    override fun parse(value: String): Int? = value.toIntOrNull()
}
