package net.thebrokenscript.brokencore.impl.compat.iris

import com.mojang.blaze3d.vertex.VertexFormat
import fuzs.extensibleenums.api.v2.core.EnumAppender
import fuzs.extensibleenums.impl.BuiltInEnumFactoriesImpl
import net.irisshaders.iris.gl.blending.AlphaTest
import net.irisshaders.iris.gl.state.FogMode
import net.irisshaders.iris.pipeline.programs.ShaderKey
import net.irisshaders.iris.shaderpack.loading.ProgramId
import net.thebrokenscript.brokencore.api.client.shader.IrisTerrainShaderInfo

@Suppress("UnstableApiUsage")
fun createShaderKey(layer: IrisTerrainShaderInfo): ShaderKey {
    val id = layer.name.toDebugFileName().uppercase()
    val masq = layer.masqueradeKey.invoke()
    val lightingModelField = ShaderKey::class.java.getDeclaredField("lightingModel")

    lightingModelField.isAccessible = true

    val lightingModel = lightingModelField.get(masq)

    EnumAppender
        .create(
            ShaderKey::class.java,
            ProgramId::class.java,
            AlphaTest::class.java,
            VertexFormat::class.java,
            FogMode::class.java,
            Class.forName("net.irisshaders.iris.pipeline.programs.ShaderKey\$LightingModel")
        )
        .addEnumConstant(id, masq.program, masq.alphaTest, masq.vertexFormat, masq.fogMode, lightingModel)
        .applyTo(ShaderKey::class.java)

    return BuiltInEnumFactoriesImpl.testEnumValueAddition(ShaderKey::class.java, id)
}

@Suppress("UnstableApiUsage")
fun createShadowShaderKey(layer: IrisTerrainShaderInfo): ShaderKey {
    val id = "SHADOW_" + layer.name.toDebugFileName().uppercase()
    val masq = layer.masqueradeShadowKey.invoke()
    val lightingModelField = ShaderKey::class.java.getDeclaredField("lightingModel")

    lightingModelField.isAccessible = true

    val lightingModel = lightingModelField.get(masq)

    EnumAppender
        .create(
            ShaderKey::class.java,
            ProgramId::class.java,
            AlphaTest::class.java,
            VertexFormat::class.java,
            FogMode::class.java,
            Class.forName("net.irisshaders.iris.pipeline.programs.ShaderKey\$LightingModel")
        )
        .addEnumConstant(id, masq.program, masq.alphaTest, masq.vertexFormat, masq.fogMode, lightingModel)
        .applyTo(ShaderKey::class.java)

    return BuiltInEnumFactoriesImpl.testEnumValueAddition(ShaderKey::class.java, id)
}
