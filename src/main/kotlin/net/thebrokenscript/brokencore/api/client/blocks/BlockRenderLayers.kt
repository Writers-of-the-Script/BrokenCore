package net.thebrokenscript.brokencore.api.client.blocks

import com.mojang.logging.LogUtils
import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.miximpl.name
import net.thebrokenscript.brokencore.api.platform.PlatformRendering
import net.thebrokenscript.brokencore.impl.client.uniforms.UniformDesc

object BlockRenderLayers {
    private val logger = LogUtils.getLogger()

    @JvmField
    val layers = linkedMapOf<ResourceLocation, RenderType>()

    @JvmField
    @Volatile
    var orderedLayers: List<@JvmSuppressWildcards RenderType> = emptyList()

    @JvmField
    val reverseLayers = hashMapOf<RenderType, ResourceLocation>()

    @JvmField
    val reverseLayersByName = hashMapOf<String, ResourceLocation>()

    @JvmField
    val uniformDescs = hashMapOf<ResourceLocation, List<UniformDesc>>()

    @JvmField
    val extraSamplers = hashMapOf<ResourceLocation, List<UniformDesc>>()

    @JvmField
    val metadata = hashMapOf<ResourceLocation, RenderLayerInfo>()

    @JvmStatic
    val lock = Any()

    var dirtyPasses = false
    var dirtyMats = false

    @JvmField
    @Volatile
    var version = 0

    fun register(cb: BlockRenderLayerBuilder.() -> Unit) {
        synchronized(lock) {
            val layer = BlockRenderLayerBuilder().apply(cb).build()

            logger.info("Registering render layer: ${layer.id}")

            val id = layer.id!!
            val renderType = layer.renderType!!

            PlatformRendering.registerChunkRenderType(renderType)

            layers[id] = renderType
            reverseLayers[renderType] = id
            reverseLayersByName[renderType.name] = id
            metadata[id] = layer.info()
            layer.sodiumShader?.let { BCLayerShaders.set(id, it) }

            val list = layer.uniforms.build()
            val uniforms = list.filter { it !is UniformDesc.I || !it.isSampler }
            val samplers = list.filter { it is UniformDesc.I && it.isSampler }

            uniformDescs[id] = uniforms
            extraSamplers[id] = samplers

            for (block in layer.blocks) BlockRenderTypes.register(block, renderType)
            for ((block, filter) in layer.stateBlocks) BlockRenderTypes.registerStates(block, filter, renderType)

            dirtyPasses = true
            dirtyMats = true
            orderedLayers = layers.values.toList()
            version++
        }
    }
}
