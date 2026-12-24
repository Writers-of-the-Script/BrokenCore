package net.thebrokenscript.brokencore.api.client.cutscene.legacy_editor.components

import io.wispforest.owo.ui.component.TextBoxComponent
import io.wispforest.owo.ui.core.Sizing
import java.util.*
import kotlin.reflect.KMutableProperty0

abstract class NumberBox<T : Number> @JvmOverloads constructor(
    horizontalSizing: Sizing,
    field: KMutableProperty0<T>? = null,
    update: () -> Unit = {}
) : TextBoxComponent(horizontalSizing) {
    var numValue
        get() = actualNumValue
        set(value) {
            actualNumValue = value
            setNumValue()
        }

    var changeCallback: (T) -> Unit = {}

    init {
        if (field != null) {
            numValue = field.get()

            changeCallback = {
                field.set(it)
                update()
            }
        }
    }

    protected abstract val zero: T
    protected abstract fun parse(value: String): T?

    private var actualNumValue: T = zero

    init {
        setFilter {
            val extraAllowed = if (zero is Float || zero is Double) arrayOf('-', '.') else arrayOf('-')

            it
                .toCharArray()
                .all { c -> c.isDigit() || extraAllowed.contains(c) } && extraAllowed.all { x -> it.count { c -> c == x } < 2 }
        }
    }

    fun setNumValue() {
        val parsed = parse(value)

        if (parsed != null) {
            actualNumValue = parsed
        }

        val msg = when {
            actualNumValue !is Double && actualNumValue !is Float -> actualNumValue.toString()
            actualNumValue == zero -> "0.000"
            else -> "%.3f".format(actualNumValue, Locale.US)
        }

        text(msg)

        // otherwise you would have a *slightly* different value because of precision
        actualNumValue = parse(msg) ?: actualNumValue
        changeCallback(actualNumValue)
    }

    override fun onFocusLost() {
        super.onFocusLost()
        setNumValue()
    }
}
