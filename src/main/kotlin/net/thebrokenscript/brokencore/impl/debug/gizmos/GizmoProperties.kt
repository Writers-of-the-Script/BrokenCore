package net.thebrokenscript.brokencore.impl.debug.gizmos

interface GizmoProperties {
    fun setAlwaysOnTop(): GizmoProperties
    fun persistForMillis(milliseconds: Int): GizmoProperties
    fun fadeOut(): GizmoProperties
}
