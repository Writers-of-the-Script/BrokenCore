package net.thebrokenscript.brokencore.impl.mixinterfaces

import net.minecraft.world.phys.AABB

fun interface RenderBoundsModifier {
    fun modify(partialTicks: Float): AABB
}

interface ParticleRenderBoundsExt {
    fun `bc$setRenderBoundsModifier`(modifier: RenderBoundsModifier?)
    fun `bc$getRenderBoundsModifier`(): RenderBoundsModifier?
}