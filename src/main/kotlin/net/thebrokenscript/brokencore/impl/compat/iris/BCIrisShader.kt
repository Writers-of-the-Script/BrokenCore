@file:Suppress("OVERRIDE_DEPRECATION")

package net.thebrokenscript.brokencore.impl.compat.iris

import com.google.common.collect.ImmutableSet
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import net.caffeinemc.mods.sodium.client.gl.device.GLRenderDevice
import net.caffeinemc.mods.sodium.client.gl.shader.uniform.*
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ChunkShaderInterface
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ShaderBindingContext
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.impl.CompactChunkVertex
import net.irisshaders.iris.api.v0.IrisApi
import net.irisshaders.iris.gl.IrisRenderSystem
import net.irisshaders.iris.gl.blending.BlendModeOverride
import net.irisshaders.iris.gl.blending.BufferBlendOverride
import net.irisshaders.iris.gl.program.ProgramImages
import net.irisshaders.iris.gl.program.ProgramSamplers
import net.irisshaders.iris.gl.program.ProgramUniforms
import net.irisshaders.iris.gl.state.FogMode
import net.irisshaders.iris.mixin.texture.TextureAtlasAccessor
import net.irisshaders.iris.pipeline.IrisRenderingPipeline
import net.irisshaders.iris.pipeline.programs.GlUniformMatrix3f
import net.irisshaders.iris.pipeline.programs.SodiumPrograms
import net.irisshaders.iris.samplers.IrisSamplers
import net.irisshaders.iris.uniforms.CapturedRenderingState
import net.irisshaders.iris.uniforms.CommonUniforms
import net.irisshaders.iris.uniforms.builtin.BuiltinReplacementUniforms
import net.irisshaders.iris.uniforms.custom.CustomUniforms
import net.irisshaders.iris.vertices.ImmediateState
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.blocks.BlockRenderLayers
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.impl.client.uniforms.UniformDesc
import net.thebrokenscript.brokencore.impl.compat.sodium.SodiumUniformBinding
import net.thebrokenscript.brokencore.impl.mixin.compat.iris.SodiumProgramsAccessor
import org.joml.Matrix3f
import org.joml.Matrix4f
import org.joml.Matrix4fc
import org.lwjgl.opengl.GL20C
import java.util.function.Supplier

class BCIrisShader(
    private val name: ResourceLocation,
    pipeline: IrisRenderingPipeline,
    sodiumPrograms: SodiumPrograms,
    pass: TerrainRenderPass,
    cx: ShaderBindingContext,
    handle: Int,
    blendModeOverride: BlendModeOverride?,
    bufferBlendOverrides: MutableList<BufferBlendOverride>,
    customUniforms: CustomUniforms,
    flipState: Supplier<ImmutableSet<Int>>,
    private val alphaTest: Float,
    private val containsTessellation: Boolean
) : ChunkShaderInterface {
    private val uniformModelViewMatrix = cx.bindUniformOptional("iris_ModelViewMatrix", ::GlUniformMatrix4f)
    private val uniformModelViewMatrixInv = cx.bindUniformOptional("iris_ModelViewMatrixInverse", ::GlUniformMatrix4f)
    private val uniformProjectionMatrix = cx.bindUniformOptional("iris_ProjectionMatrix", ::GlUniformMatrix4f)
    private val uniformProjectionMatrixInv = cx.bindUniformOptional("iris_ProjectionMatrixInv", ::GlUniformMatrix4f)
    private val uniformNormalMatrix = cx.bindUniformOptional("iris_NormalMatrix", ::GlUniformMatrix3f)
    private val uniformRegionOffset = cx.bindUniformOptional("u_RegionOffset", ::GlUniformFloat3v)
    private val uniformTexCoordShrink = cx.bindUniformOptional("u_TexCoordShrink", ::GlUniformFloat2v)
    private val uniformGameTime = cx.bindUniformOptional("u_GameTime", ::GlUniformFloat)
    private val uniformScreenSize = cx.bindUniformOptional("u_ScreenSize", ::GlUniformFloat2v)
    private val uniformIrisActive = cx.bindUniformOptional("u_IrisActive", ::GlUniformInt)

    private val customSamplerUniforms = mutableListOf<GlUniformInt?>()
    private val customSamplerGetters = mutableListOf<() -> Int>()

    private val extraUniforms: List<SodiumUniformBinding> =
        BlockRenderLayers.uniformDescs[name]?.map { SodiumUniformBinding(it, cx) } ?: emptyList()

    private val images: ProgramImages
    private val samplers: ProgramSamplers
    private val uniforms: ProgramUniforms
    private val customUniforms: CustomUniforms
    private val blendModeOverride: BlendModeOverride?
    private val bufferBlendOverrides: MutableList<BufferBlendOverride>

    init {
        uniforms = buildUniforms(handle, customUniforms)

        this.customUniforms = customUniforms

        BlockRenderLayers.extraSamplers[name]?.forEach {
            if (it is UniformDesc.I) {
                customSamplerGetters.add(it.get)
                customSamplerUniforms.add(cx.bindUniformOptional(it.name, ::GlUniformInt))
            }
        }

        val realPass =
            runCatching { (sodiumPrograms as SodiumProgramsAccessor).`bc$mapTerrainRenderPass`(pass) }.getOrDefault(
                SodiumPrograms.Pass.TERRAIN
            )

        val isShadowPass = realPass == SodiumPrograms.Pass.SHADOW || realPass == SodiumPrograms.Pass.SHADOW_CUTOUT

        samplers = buildSamplers(pipeline, handle, isShadowPass, flipState)
        images = buildImages(pipeline, handle, isShadowPass, flipState)

        this.blendModeOverride = blendModeOverride
        this.bufferBlendOverrides = bufferBlendOverrides
    }

    private fun reservedUnits(): ImmutableSet<Int> =
        ImmutableSet.builder<Int>()
            .addAll(IrisSamplers.SODIUM_RESERVED_TEXTURE_UNITS)
            .apply { for (i in customSamplerGetters.indices) add(CUSTOM_UNIT_BASE + i) }
            .build()

    private fun buildUniforms(handle: Int, customUniforms: CustomUniforms): ProgramUniforms {
        val builder = ProgramUniforms.builder("${name.namespace}_${name.path}", handle)

        CommonUniforms.addDynamicUniforms(builder, FogMode.PER_VERTEX)
        customUniforms.assignTo(builder)
        BuiltinReplacementUniforms.addBuiltinReplacementUniforms(builder)
        customUniforms.mapholderToPass(builder, this)

        return builder.buildUniforms()
    }

    private fun buildSamplers(
        pipeline: IrisRenderingPipeline,
        handle: Int,
        isShadowPass: Boolean,
        flipState: Supplier<ImmutableSet<Int>>
    ): ProgramSamplers {
        val builder = ProgramSamplers.builder(handle, reservedUnits())

        pipeline.addGbufferOrShadowSamplers(
            builder, ProgramImages.builder(handle), flipState, isShadowPass, true, true, false
        )

        return builder.build()
    }

    private fun buildImages(
        pipeline: IrisRenderingPipeline,
        handle: Int,
        isShadowPass: Boolean,
        flipState: Supplier<ImmutableSet<Int>>
    ): ProgramImages {
        val builder = ProgramImages.builder(handle)

        pipeline.addGbufferOrShadowSamplers(
            ProgramSamplers.builder(handle, reservedUnits()),
            builder,
            flipState,
            isShadowPass,
            true,
            true,
            false
        )

        return builder.build()
    }

    override fun setRegionOffset(x: Float, y: Float, z: Float) {
        uniformRegionOffset?.set(x, y, z)
    }

    override fun setModelViewMatrix(matrix: Matrix4fc) {
        uniformModelViewMatrix?.set(matrix)

        val invertedMatrix = matrix.invert(Matrix4f())

        uniformModelViewMatrixInv?.set(invertedMatrix)

        if (uniformNormalMatrix != null) {
            val normalMatrix = invertedMatrix.transpose3x3(Matrix3f())
            uniformNormalMatrix.set(normalMatrix)
        }
    }

    override fun setProjectionMatrix(matrix: Matrix4fc) {
        uniformProjectionMatrix?.set(matrix)

        if (uniformProjectionMatrixInv != null) {
            val invertedMatrix = matrix.invert(Matrix4f())
            uniformProjectionMatrixInv.set(invertedMatrix)
        }
    }

    @Suppress("DEPRECATION")
    override fun setupState() {
        applyBlendModes()
        updateUniforms()
        images.update()
        bindTextures()
        customSamplerUniforms.forEachIndexed { index, uniform -> uniform?.setInt(CUSTOM_UNIT_BASE + index) }

        val window = MC.window

        uniformGameTime?.set(RenderSystem.getShaderGameTime())
        uniformScreenSize?.set(window.width.toFloat(), window.height.toFloat())
        extraUniforms.forEach(SodiumUniformBinding::set)
        uniformIrisActive?.set(if (IrisApi.getInstance().isShaderPackInUse) 1 else 0)

        val textureAtlas = MC.textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS) as TextureAtlasAccessor
        val subTexelPrecision = (1 shl GLRenderDevice.INSTANCE.subTexelPrecisionBits).toDouble()
        val subTexelOffset = 1f / CompactChunkVertex.TEXTURE_MAX_VALUE

        uniformTexCoordShrink?.set(
            (subTexelOffset - 1.0 / textureAtlas.callGetWidth().toDouble() / subTexelPrecision).toFloat(),
            (subTexelOffset - 1.0 / textureAtlas.callGetHeight().toDouble() / subTexelPrecision).toFloat()
        )

        if (containsTessellation) {
            ImmediateState.usingTessellation = true
        }
    }

    private fun bindTextures() {
        IrisRenderSystem.bindTextureToUnit(GL20C.GL_TEXTURE_2D, 0, RenderSystem.getShaderTexture(0))
        IrisRenderSystem.bindTextureToUnit(GL20C.GL_TEXTURE_2D, 2, RenderSystem.getShaderTexture(2))


        customSamplerGetters.forEachIndexed { index, get ->
            IrisRenderSystem.bindTextureToUnit(GL20C.GL_TEXTURE_2D, CUSTOM_UNIT_BASE + index, get())
        }

        GlStateManager._activeTexture(GL20C.GL_TEXTURE0)
    }

    private fun applyBlendModes() {
        blendModeOverride?.apply()
        bufferBlendOverrides.forEach(BufferBlendOverride::apply)
    }

    private fun updateUniforms() {
        CapturedRenderingState.INSTANCE.currentAlphaTest = alphaTest
        samplers.update()
        uniforms.update()
        customUniforms.push(this)
    }

    override fun resetState() {
        ProgramUniforms.clearActiveUniforms()
        ProgramSamplers.clearActiveSamplers()
        BlendModeOverride.restore()
        Minecraft.getInstance().mainRenderTarget.bindWrite(false)
        ImmediateState.usingTessellation = false
    }

    private companion object {
        const val CUSTOM_UNIT_BASE = 3
    }
}