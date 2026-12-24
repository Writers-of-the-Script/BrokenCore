package net.thebrokenscript.brokencore.neoforge

import com.mojang.blaze3d.platform.Window
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceProvider
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers
import net.thebrokenscript.brokencore.api.client.shader.BCShader
import net.thebrokenscript.brokencore.impl.client.uniforms.VanillaUniformBinding
import org.joml.Matrix4f

class XShaderInstance(
    prov: ResourceProvider, private val loc: ResourceLocation, fmt: VertexFormat, private val allowIris: Boolean
) : ShaderInstance(prov, loc, fmt), BCShader {

    @Suppress("unused", "FunctionName")
    fun `iris$skipDraw`(): Boolean = allowIris

    private val customUniforms: List<VanillaUniformBinding> by lazy {
        (BlockRenderLayers.uniformDescs[loc] ?: emptyList()).map { desc ->
                VanillaUniformBinding(desc).also {
                    it.bind(
                        this
                    )
                }
            }
    }

    override fun setDefaultUniforms(
        mode: VertexFormat.Mode,
        frustumMatrix: Matrix4f,
        projectionMatrix: Matrix4f,
        window: Window,
    ) {
        super.setDefaultUniforms(mode, frustumMatrix, projectionMatrix, window)
        customUniforms.forEach(VanillaUniformBinding::set)
    }
}