package net.thebrokenscript.brokencore.api.util

import net.minecraft.data.models.blockstates.Condition
import net.minecraft.data.models.blockstates.Variant

object Models {
    fun variant(block: Variant.() -> Unit) = Variant().apply(block)
    fun cond(block: Condition.TerminalCondition.() -> Unit): Condition.TerminalCondition = Condition.condition().apply(block)
}