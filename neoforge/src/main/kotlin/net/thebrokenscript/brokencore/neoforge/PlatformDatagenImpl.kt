package net.thebrokenscript.brokencore.neoforge

import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.server.packs.repository.Pack
import net.neoforged.fml.ModList
import net.neoforged.neoforge.resource.ResourcePackLoader
import net.thebrokenscript.brokencore.api.platform.PlatformDatagen
import net.thebrokenscript.brokencore.neoforge.mixin.DatagenModLoaderAccessor
import net.thebrokenscript.brokencore.neoforge.mixin.ExistingFileHelperAccessor

class PlatformDatagenImpl : PlatformDatagen {
    override fun createPackForMod(modId: String): Pack.ResourcesSupplier =
        ResourcePackLoader.createPackForMod(ModList.get().getModFileById(modId))

    override fun createFileHelper(): ExistingFileHelper = helper

    companion object {
        private val helper by lazy {
            (DatagenModLoaderAccessor.`brokencore$getExistingFileHelper`() as ExistingFileHelperAccessor).let {
                ExistingFileHelper(
                    it.`brokencore$getClientResources`(),
                    it.`brokencore$getServerData`(),
                    it.`brokencore$getEnable`(),
                    it.`brokencore$getGenerated`()
                )
            }
        }
    }
}
