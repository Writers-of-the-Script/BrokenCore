package net.thebrokenscript.brokencore.api

import net.minecraft.resources.ResourceLocation

object BCApi {
    const val MOD_ID = "brokencore"

    /**
     * unless something big happens, we don't support fabulous vanilla graphics, it breaks ton of shit with custom shaders
     */
    const val FABULOUS_NOT_SUPPORTED = true

    @JvmStatic
    fun id(id: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, id)

}