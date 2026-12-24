package net.thebrokenscript.brokencore.impl.debug.gizmos

interface Gizmo {
    fun emit(primitives: GizmoPrimitives, alphaMultiplier: Float)
}