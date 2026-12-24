package net.thebrokenscript.brokencore.api.asm.enums

import org.objectweb.asm.Opcodes.*

enum class MethodVisibilityType(val opcode: Int) {
    PUBLIC(ACC_PUBLIC),
    PROTECTED(ACC_PROTECTED),
    PRIVATE(ACC_PRIVATE),
    SYNTHETIC(ACC_SYNTHETIC),
    STATIC(ACC_STATIC)
}