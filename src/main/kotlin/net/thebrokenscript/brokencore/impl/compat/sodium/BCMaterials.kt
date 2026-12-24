package net.thebrokenscript.brokencore.impl.compat.sodium

import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.Material
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.material.parameters.AlphaCutoffParameter
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers
import net.thebrokenscript.brokencore.api.client.blocks.RenderLayerInfo

object BCMaterials {
    private val cache = hashMapOf<ResourceLocation, Material>()
    private var cached = false

    @JvmStatic
    fun get(): Map<ResourceLocation, Material> {
        synchronized(BlockRenderLayers.lock) {
            if (!cached || BlockRenderLayers.dirtyMats) {
                cached = true
                BlockRenderLayers.dirtyMats = false
                cache.clear()

                for ((id, pass) in BCPasses.get()) {
                    val info = BlockRenderLayers.metadata[id] ?: RenderLayerInfo()

                    val param = when (info.alphaCutoff) {
                        BCAlphaCutoff.ZERO -> AlphaCutoffParameter.ZERO
                        BCAlphaCutoff.ONE_TENTH -> AlphaCutoffParameter.ONE_TENTH
                        BCAlphaCutoff.HALF -> AlphaCutoffParameter.HALF
                        BCAlphaCutoff.ONE -> AlphaCutoffParameter.ONE
                    }

                    cache[id] = Material(pass, param, info.mipped)
                }
            }

            return cache
        }
    }
}
