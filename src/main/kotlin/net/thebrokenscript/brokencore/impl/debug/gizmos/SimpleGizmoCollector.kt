package net.thebrokenscript.brokencore.impl.debug.gizmos

import net.minecraft.Util
import net.minecraft.util.Mth


class SimpleGizmoCollector : GizmoCollector {
    val gizmos = mutableListOf<GizmoInstance>()
    private val temporaryGizmos = mutableListOf<GizmoInstance>()

    override fun add(gizmo: Gizmo): GizmoProperties {
        val instance = GizmoInstance(gizmo)
        gizmos.add(instance)
        return instance
    }

    fun drainGizmos(): MutableList<GizmoInstance> {
        val result = ArrayList(gizmos)

        result.addAll(temporaryGizmos)

        val currentMillis: Long = Util.getMillis()

        gizmos.removeIf { gizmo: GizmoInstance? -> gizmo!!.expireTimeMillis < currentMillis }
        temporaryGizmos.clear()

        return result
    }

    fun addTemporaryGizmos(gizmos: MutableCollection<GizmoInstance>) {
        temporaryGizmos.addAll(gizmos)
    }

    class GizmoInstance(private val gizmo: Gizmo) : GizmoProperties {
        var isAlwaysOnTop: Boolean = false
            private set

        private var startTimeMillis: Long = 0

        var expireTimeMillis: Long = 0
            private set

        private var shouldFadeOut = false

        override fun setAlwaysOnTop(): GizmoProperties {
            isAlwaysOnTop = true
            return this
        }

        override fun persistForMillis(milliseconds: Int): GizmoProperties {
            startTimeMillis = Util.getMillis()
            expireTimeMillis = startTimeMillis + milliseconds
            return this
        }

        override fun fadeOut(): GizmoProperties {
            shouldFadeOut = true
            return this
        }

        fun getAlphaMultiplier(currentMillis: Long): Float {
            if (shouldFadeOut) {
                val duration = expireTimeMillis - startTimeMillis
                val timeSinceStart = currentMillis - startTimeMillis
                return 1.0f - Mth.clamp(timeSinceStart.toFloat() / duration.toFloat(), 0.0f, 1.0f)
            } else {
                return 1.0f
            }
        }

        fun gizmo(): Gizmo = gizmo
    }
}