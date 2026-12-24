package net.thebrokenscript.brokencore.impl.compat.iris

import net.irisshaders.iris.Iris
import net.irisshaders.iris.pipeline.ShaderRenderingPipeline
import net.irisshaders.iris.pipeline.programs.ShaderKey
import net.irisshaders.iris.shadows.ShadowRenderer
import net.irisshaders.iris.vertices.ImmediateState
import net.minecraft.client.renderer.ShaderInstance
import net.thebrokenscript.brokencore.api.client.shader.IrisTerrainShaderInfo
import java.util.function.Supplier

class ImplPostSetupBackend : IrisPostSetupBackend {
    override fun mapSupplier(
        info: IrisTerrainShaderInfo, sup: Supplier<ShaderInstance>
    ): Supplier<ShaderInstance> {
        val normal = createShaderKey(info)
        val shadow = createShadowShaderKey(info)

        return Supplier {
            when {
                ShadowRenderer.ACTIVE -> getOverride(shadow) ?: sup.get()
                shouldOverrideShaders() -> getOverride(normal) ?: sup.get()
                else -> sup.get()
            }
        }
    }

    private fun shouldOverrideShaders(): Boolean {
        val pipeline = Iris.getPipelineManager().pipelineNullable

        return if (pipeline is ShaderRenderingPipeline) pipeline.shouldOverrideShaders() else false
    }

    private fun getOverride(key: ShaderKey): ShaderInstance? {
        val pipeline = Iris.getPipelineManager().pipelineNullable

        if (pipeline is ShaderRenderingPipeline && !ImmediateState.bypass) {
            return pipeline.shaderMap.getShader(key)
        }

        return null
    }
}