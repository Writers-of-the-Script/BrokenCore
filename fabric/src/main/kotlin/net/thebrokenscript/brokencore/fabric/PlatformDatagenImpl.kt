package net.thebrokenscript.brokencore.fabric

import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.server.packs.PathPackResources
import net.minecraft.server.packs.repository.Pack
import net.thebrokenscript.brokencore.api.platform.PlatformDatagen

class PlatformDatagenImpl : PlatformDatagen {
    @Suppress("DEPRECATION") override fun createPackForMod(modId: String): Pack.ResourcesSupplier =
        PathPackResources.PathResourcesSupplier(
            FabricLoader.getInstance().getModContainer(modId).get().rootPath
        )

    override fun createFileHelper(): ExistingFileHelper = helper

    companion object {
        private val helper by lazy {
            ExistingFileHelper.withResourcesFromArg()
        }
    }
}