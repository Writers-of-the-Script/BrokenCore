package net.thebrokenscript.brokencore.api.client

import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.impl.compat.iris.IrisReloadHook

object BCShaderReload : ResourceManagerReloadListener {
    override fun onResourceManagerReload(manager: ResourceManager) {
        if (PlatformUtil.isModLoadedEarly("iris")) IrisReloadHook.rebuildPipeline()

        if (MC.level != null) MC.levelRenderer.allChanged()
    }
}