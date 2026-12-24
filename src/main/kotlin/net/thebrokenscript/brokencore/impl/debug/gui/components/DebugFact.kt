package net.thebrokenscript.brokencore.impl.debug.gui.components

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import java.util.*


class DebugFact {
    private val component: MutableComponent = Component.empty()

    fun text(component: Component): DebugFact {
        this.component.append(component)
        return this
    }

    fun text(string: String): DebugFact {
        component.append(string)
        return this
    }

    fun value(value: String): DebugFact {
        component.append(Component.literal(value).withStyle(VALUE_STYLE))
        return this
    }

    fun value(value: Long): DebugFact = value(value.toString())
    fun value(value: Int): DebugFact = value(value.toString())
    fun formattedValue(format: String, vararg args: Any?): DebugFact = value(String.format(Locale.ROOT, format, *args))
    fun result(): Component = component

    companion object {
        private val VALUE_STYLE = Style.EMPTY.withColor(-1)
    }
}