package net.thebrokenscript.brokencore.impl.registry

import net.minecraft.core.registries.Registries
import net.thebrokenscript.brokencore.api.util.VoronoiWebFunction
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object BCDensity {
    init {
        BCReg.generic(Registries.DENSITY_FUNCTION_TYPE, "voronoi_web") { VoronoiWebFunction.MAP_CODEC }
    }
}