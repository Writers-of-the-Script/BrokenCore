package net.thebrokenscript.brokencore.api.client.blocks

import net.minecraft.resources.ResourceLocation

object BCLayerShaders {
    private val overrides = HashMap<ResourceLocation, ResourceLocation>()

    @JvmStatic
    fun set(layer: ResourceLocation, shader: ResourceLocation) {
        overrides[layer] = shader
    }

    @JvmStatic
    fun shaderFor(layer: ResourceLocation): ResourceLocation = overrides[layer] ?: layer
}