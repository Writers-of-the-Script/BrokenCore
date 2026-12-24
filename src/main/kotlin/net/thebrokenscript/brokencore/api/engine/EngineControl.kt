package net.thebrokenscript.brokencore.api.engine

import net.thebrokenscript.brokencore.impl.event.engine.DefaultEngineControl

object EngineControl {
    private val controls: MutableMap<String, EngineController> =
        mutableMapOf(DefaultEngineControl.namespace to DefaultEngineControl)

    fun register(control: EngineController) {
        controls[control.namespace] = control
    }

    fun all(): Map<String, EngineController> = controls
    fun forNamespace(namespace: String): EngineController? = controls[namespace]
}
