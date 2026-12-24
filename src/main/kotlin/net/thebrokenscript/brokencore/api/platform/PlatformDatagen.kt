package net.thebrokenscript.brokencore.api.platform

import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.server.packs.repository.Pack
import java.util.ServiceLoader

interface PlatformDatagen {
    fun createPackForMod(modId: String): Pack.ResourcesSupplier
    fun createFileHelper(): ExistingFileHelper

    companion object : PlatformDatagen by ServiceLoader.load(PlatformDatagen::class.java).first()
}
