package net.thebrokenscript.brokencore.impl.compat.sodium

import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass
import net.minecraft.client.renderer.RenderType

class BCTerrainRenderPass(
    renderType: RenderType,
    isTranslucent: Boolean,
    allowFragmentDiscard: Boolean,
    val masqueradePass: (() -> TerrainRenderPass)?
) : TerrainRenderPass(
    renderType, isTranslucent, allowFragmentDiscard
)
