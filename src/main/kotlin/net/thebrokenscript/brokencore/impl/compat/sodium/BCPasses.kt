package net.thebrokenscript.brokencore.impl.compat.sodium

import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers
import net.thebrokenscript.brokencore.api.client.blocks.RenderLayerInfo

object BCPasses {
    private val cache = hashMapOf<ResourceLocation, TerrainRenderPass>()
    private val revCache = hashMapOf<TerrainRenderPass, ResourceLocation>()
    private var cached = false

    @JvmStatic
    fun get(): Map<ResourceLocation, TerrainRenderPass> {
        synchronized(BlockRenderLayers.lock) {
            if (!cached || BlockRenderLayers.dirtyPasses) {
                cached = true
                BlockRenderLayers.dirtyPasses = false
                cache.clear()
                revCache.clear()

                for ((id, rt) in BlockRenderLayers.layers) {
                    val info = BlockRenderLayers.metadata[id] ?: RenderLayerInfo()

                    cache[id] =
                        BCTerrainRenderPass(rt, info.translucent, info.allowFragmentDiscard, info.masqueradePass)
                    revCache[cache[id]!!] = id
                }

                BlockRenderLayers.dirtyMats = true
            }

            return cache
        }
    }

    @JvmStatic
    fun getReverse(): Map<TerrainRenderPass, ResourceLocation> {
        get()

        return revCache
    }
}