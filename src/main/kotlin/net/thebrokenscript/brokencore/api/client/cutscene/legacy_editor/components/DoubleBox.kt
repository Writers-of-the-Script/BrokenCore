package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.components

import io.wispforest.owo.ui.core.Sizing
import kotlin.reflect.KMutableProperty0

open class DoubleBox(
    horizontalSizing: Sizing,
    field: KMutableProperty0<Double>? = null,
    update: () -> Unit = {}
) : NumberBox<Double>(horizontalSizing, field, update) {
    override val zero: Double = 0.0
    override fun parse(value: String): Double? = value.toDoubleOrNull()
}
