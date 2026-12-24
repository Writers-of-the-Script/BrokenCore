package net.thebrokenscript.brokencore.impl.compat.iris

import net.irisshaders.iris.Iris

object IrisReloadHook {
    fun rebuildPipeline() {
        Iris.getPipelineManager().destroyPipeline()
    }
}