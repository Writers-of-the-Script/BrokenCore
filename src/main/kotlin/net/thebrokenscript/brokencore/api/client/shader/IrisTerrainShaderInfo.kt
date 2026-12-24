package net.thebrokenscript.brokencore.api.client.shader

import com.mojang.blaze3d.vertex.VertexFormat
import net.irisshaders.iris.pipeline.programs.ShaderKey
import net.minecraft.resources.ResourceLocation

data class IrisTerrainShaderInfo(
    val name: ResourceLocation,
    val vertexFormat: VertexFormat,
    val masqueradeKey: () -> ShaderKey,
    val masqueradeShadowKey: () -> ShaderKey,
)
