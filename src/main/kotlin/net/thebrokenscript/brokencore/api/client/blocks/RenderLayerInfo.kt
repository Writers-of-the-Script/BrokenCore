package net.thebrokenscript.brokencore.api.client.blocks

import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass
import net.irisshaders.iris.pipeline.programs.ShaderKey
import net.minecraft.client.renderer.RenderType
import net.thebrokenscript.brokencore.impl.compat.sodium.BCAlphaCutoff

class RenderLayerInfo(
    val mipped: Boolean = true,
    val alphaCutoff: BCAlphaCutoff = BCAlphaCutoff.ZERO,
    val allowFragmentDiscard: Boolean = false,
    val translucent: Boolean = false,
    val masquerade: (() -> RenderType)? = null,
    val masqueradePass: (() -> TerrainRenderPass)? = null,
    val masqueradeShaderKey: (() -> ShaderKey)? = null,
    val masqueradeShadowShaderKey: (() -> ShaderKey)? = null,
    val allowIris: Boolean = false,
    val isOpaque: Boolean = false,
    val irisUsePackProgram: Boolean = false,
)