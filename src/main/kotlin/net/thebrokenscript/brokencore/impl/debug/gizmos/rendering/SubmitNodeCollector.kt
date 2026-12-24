package net.thebrokenscript.brokencore.impl.debug.gizmos.rendering


interface SubmitNodeCollector {
    fun submitGizmoPrimitives(group: DrawableGizmoPrimitives.Group, onTop: Boolean)
}