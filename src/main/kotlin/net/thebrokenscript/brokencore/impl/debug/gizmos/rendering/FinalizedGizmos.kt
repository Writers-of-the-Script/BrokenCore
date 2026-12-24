package net.thebrokenscript.brokencore.impl.debug.gizmos.rendering

@JvmRecord
data class FinalizedGizmos(
    val standardPrimitives: DrawableGizmoPrimitives,
    val alwaysOnTopPrimitives: DrawableGizmoPrimitives
)
