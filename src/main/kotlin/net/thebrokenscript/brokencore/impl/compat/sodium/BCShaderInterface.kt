package net.thebrokenscript.brokencore.impl.compat.sodium

import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import net.caffeinemc.mods.sodium.client.gl.device.GLRenderDevice
import net.caffeinemc.mods.sodium.client.gl.shader.uniform.*
import net.caffeinemc.mods.sodium.client.render.chunk.shader.*
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.impl.CompactChunkVertex
import net.caffeinemc.mods.sodium.client.util.TextureUtil
import net.minecraft.client.renderer.texture.TextureAtlas
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.impl.client.uniforms.UniformDesc
import net.thebrokenscript.brokencore.impl.mixin.compat.sodium.BCTextureAtlasAccessor
import org.joml.Matrix4fc
import org.lwjgl.opengl.GL32C
import java.util.*

@Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
class BCShaderInterface(cx: ShaderBindingContext, options: ChunkShaderOptions) : ChunkShaderInterface {
    private val uniformTextures = EnumMap<ChunkShaderTextureSlot, GlUniformInt?>(ChunkShaderTextureSlot::class.java)
    private val uniformModelViewMatrix = cx.bindUniformOptional("u_ModelViewMatrix", ::GlUniformMatrix4f)
    private val uniformProjectionMatrix = cx.bindUniformOptional("u_ProjectionMatrix", ::GlUniformMatrix4f)
    private val uniformRegionOffset = cx.bindUniformOptional("u_RegionOffset", ::GlUniformFloat3v)
    private val uniformTexCoordShrink = cx.bindUniformOptional("u_TexCoordShrink", ::GlUniformFloat2v)
    private val uniformGameTime = cx.bindUniformOptional("u_GameTime", ::GlUniformFloat)
    private val uniformScreenSize = cx.bindUniformOptional("u_ScreenSize", ::GlUniformFloat2v)
    private val customSamplerGetters = mutableListOf<() -> Int>()
    private val customSamplerUniforms = mutableListOf<GlUniformInt?>()

    private val customUniforms: List<SodiumUniformBinding> =
        BCPasses.getReverse()[options.pass]
            ?.let { BlockRenderLayers.uniformDescs[it] }
            ?.map { SodiumUniformBinding(it, cx) }
            ?: emptyList()

    private val fogShader: ChunkShaderFogComponent?

    init {
        uniformTextures[ChunkShaderTextureSlot.BLOCK] = cx.bindUniformOptional("u_BlockTex", ::GlUniformInt)
        uniformTextures[ChunkShaderTextureSlot.LIGHT] = cx.bindUniformOptional("u_LightTex", ::GlUniformInt)
        val id = BCPasses.getReverse()[options.pass]
        val extraSamplers = BlockRenderLayers.extraSamplers[id]
        extraSamplers?.forEach{
            if (it is UniformDesc.I) {
                customSamplerUniforms.add(cx.bindUniformOptional(it.name, ::GlUniformInt))
                customSamplerGetters.add(it.get)
            }
        }
        fogShader = try {
            options.fog().factory.apply(cx)
        } catch (_: Exception) {
            null
        }
    }

    override fun setupState() {
        bindTexture(ChunkShaderTextureSlot.BLOCK, TextureUtil.getBlockTextureId())
        bindTexture(ChunkShaderTextureSlot.LIGHT, TextureUtil.getLightTextureId())
        customSamplerUniforms.forEachIndexed { index, _ ->
            bindCustomTexture(index)
        }
        val window = MC.window

        uniformGameTime?.set(RenderSystem.getShaderGameTime())
        uniformScreenSize?.set(window.width.toFloat(), window.height.toFloat())
        customUniforms.forEach(SodiumUniformBinding::set)

        val textureAtlas = MC.textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS) as BCTextureAtlasAccessor
        val subTexelPrecision = (1 shl GLRenderDevice.INSTANCE.subTexelPrecisionBits).toDouble()
        val subTexelOffset = 1f / CompactChunkVertex.TEXTURE_MAX_VALUE

        uniformTexCoordShrink?.set(
            (subTexelOffset - 1.0 / textureAtlas.`tbs$getWidth`() / subTexelPrecision).toFloat(),
            (subTexelOffset - 1.0 / textureAtlas.`tbs$getHeight`() / subTexelPrecision).toFloat()
        )

        fogShader?.setup()
    }

    private fun bindTexture(slot: ChunkShaderTextureSlot, textureId: Int) {
        GlStateManager._activeTexture(GL32C.GL_TEXTURE0 + slot.ordinal)
        GlStateManager._bindTexture(textureId)

        uniformTextures[slot]?.setInt(slot.ordinal)
    }
    private fun bindCustomTexture(index: Int) {
        val id = customSamplerGetters[index].invoke()
        GlStateManager._activeTexture(GL32C.GL_TEXTURE2 + index)
        GlStateManager._bindTexture(id)
        customSamplerUniforms[index]?.setInt(index + 2)
    }

    override fun resetState() {
    }

    override fun setProjectionMatrix(matrix: Matrix4fc) {
        uniformProjectionMatrix?.set(matrix)
    }

    override fun setModelViewMatrix(matrix: Matrix4fc) {
        uniformModelViewMatrix?.set(matrix)
    }

    override fun setRegionOffset(x: Float, y: Float, z: Float) {
        uniformRegionOffset?.set(x, y, z)
    }
}