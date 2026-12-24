package net.thebrokenscript.brokencore.fabric

import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers
import net.thebrokenscript.brokencore.api.platform.PlatformRendering
import net.thebrokenscript.brokencore.impl.client.uniforms.VanillaUniformBinding

object FabricLayerUniforms {
    @JvmStatic
    fun bindingsFor(shader: ShaderInstance): List<VanillaUniformBinding> {
        if (!PlatformRendering.isCustomShader(shader)) return emptyList()
        val id = ResourceLocation.tryParse(shader.name) ?: return emptyList()
        return BlockRenderLayers.uniformDescs[id].orEmpty()
            .map { VanillaUniformBinding(it).also { binding -> binding.bind(shader) } }
    }
}