package net.thebrokenscript.brokencore.fabric.fluids

import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler
import net.thebrokenscript.brokencore.api.fluids.FluidInfo

class DelegateFluidRenderHandler(val info: FluidInfo) :
    SimpleFluidRenderHandler(info.stillTexture, info.flowingTexture, info.overlayTexture, info.getTintColor()) {
    // TODO: Fog
}
