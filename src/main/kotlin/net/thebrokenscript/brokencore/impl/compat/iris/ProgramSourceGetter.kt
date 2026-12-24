package net.thebrokenscript.brokencore.impl.compat.iris

import com.mojang.blaze3d.platform.GlStateManager
import net.irisshaders.iris.Iris
import net.irisshaders.iris.gl.blending.*
import net.irisshaders.iris.shaderpack.programs.ProgramSet
import net.irisshaders.iris.shaderpack.programs.ProgramSource
import net.irisshaders.iris.shaderpack.properties.ShaderProperties
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.client.blocks.RenderLayerInfo
import net.thebrokenscript.brokencore.impl.compat.sodium.BCAlphaCutoff
import net.thebrokenscript.brokencore.impl.compat.sodium.BCShaderLoader
import net.thebrokenscript.brokencore.impl.mixin.compat.iris.ShaderPackAccessor
import kotlin.jvm.optionals.getOrDefault

object ProgramSourceGetter {
    val HALF_ALPHA = AlphaTest(AlphaTestFunction.GREATER, 0.5f)

    @JvmStatic
    fun getAlphaTest(meta: RenderLayerInfo): AlphaTest = when (meta.alphaCutoff) {
        BCAlphaCutoff.ZERO -> AlphaTests.OFF
        BCAlphaCutoff.ONE_TENTH -> AlphaTests.ONE_TENTH_ALPHA
        BCAlphaCutoff.HALF -> HALF_ALPHA
        BCAlphaCutoff.ONE -> AlphaTest.ALWAYS
    }

    @JvmStatic
    @JvmOverloads
    fun get(
        shader: ResourceLocation, parent: ProgramSet, meta: RenderLayerInfo, patchIris: Boolean = true
    ): ProgramSource {
        val mode = BlendMode(
            GlStateManager.SourceFactor.ONE.value,
            GlStateManager.SourceFactor.ZERO.value,
            GlStateManager.SourceFactor.ONE.value,
            GlStateManager.SourceFactor.ZERO.value
        )

        return ProgramSource(
            shader.toString(),
            BCShaderLoader
                .getShader(shader.withSuffix(".vsh"))
                .let { if (patchIris) BCShaderLoader.patchIris(it, vertex = true) else it },
            null,
            null,
            null,
            BCShaderLoader
                .getShader(shader.withSuffix(".fsh"))
                .let { if (patchIris) BCShaderLoader.patchIris(it, vertex = false) else it },
            parent,
            Iris.getCurrentPack().map { (it as ShaderPackAccessor).`bc$getShaderProperties`() }.getOrDefault(
                ShaderProperties.empty()
            ),
            BlendModeOverride(mode)
        )
    }
}

