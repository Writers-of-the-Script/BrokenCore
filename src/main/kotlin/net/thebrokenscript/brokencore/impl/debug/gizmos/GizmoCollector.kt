package net.thebrokenscript.brokencore.impl.debug.gizmos

fun interface GizmoCollector {
    fun add(gizmo: Gizmo): GizmoProperties

    companion object {
        val IGNORED: GizmoProperties = object : GizmoProperties {
            override fun setAlwaysOnTop(): GizmoProperties = this
            override fun persistForMillis(milliseconds: Int): GizmoProperties = this
            override fun fadeOut(): GizmoProperties = this
        }

        val NOOP: GizmoCollector = GizmoCollector { IGNORED }
    }
}
