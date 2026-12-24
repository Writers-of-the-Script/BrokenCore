package net.thebrokenscript.brokencore.neoforge.fluids

import com.mojang.blaze3d.shaders.FogShape
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.FogRenderer
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions
import net.thebrokenscript.brokencore.api.fluids.FluidInfo
import org.joml.Vector3f

@Suppress("WRONG_TYPE_FOR_JAVA_OVERRIDE")
class DelegateFluidExtensions(val inner: FluidInfo) : IClientFluidTypeExtensions {
    override fun getStillTexture() = inner.stillTexture
    override fun getFlowingTexture() = inner.flowingTexture
    override fun getOverlayTexture() = inner.overlayTexture

    override fun getTintColor() = inner.getTintColor()

    override fun modifyFogColor(
        camera: Camera,
        partialTick: Float,
        level: ClientLevel,
        renderDistance: Int,
        darkenWorldAmount: Float,
        fluidFogColor: Vector3f
    ): Vector3f = inner.modifyFogColor(camera, partialTick, level, renderDistance, darkenWorldAmount, fluidFogColor)

    override fun modifyFogRender(
        camera: Camera,
        mode: FogRenderer.FogMode,
        renderDistance: Float,
        partialTick: Float,
        nearDistance: Float,
        farDistance: Float,
        shape: FogShape
    ) = inner.modifyFogRender(camera, mode, renderDistance, partialTick, nearDistance, farDistance, shape)
}