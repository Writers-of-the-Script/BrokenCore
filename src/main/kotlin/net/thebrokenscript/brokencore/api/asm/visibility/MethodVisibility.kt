package net.thebrokenscript.brokencore.api.asm.visibility

import net.thebrokenscript.brokencore.api.asm.enums.MethodVisibilityType

@JvmInline
value class MethodVisibility(val visibility: List<MethodVisibilityType>) {
    constructor(vararg visibility: MethodVisibilityType) : this(visibility.toList())
    fun toFlags(): Int {
        var i = 0
        visibility.forEach {i = i or it.opcode}
        return i
    }

}