package net.thebrokenscript.brokencore.impl.compat.iris

import net.irisshaders.iris.api.v0.IrisApi
import net.thebrokenscript.brokencore.api.client.shader.IrisTerrainShaderInfo
import net.thebrokenscript.brokencore.api.platform.PlatformUtil

object IrisCompat {
    val terrainShaders = mutableListOf<IrisTerrainShaderInfo>()

    private val irisLoaded: Boolean by lazy { PlatformUtil.isModLoaded("iris") }

    @JvmStatic
    fun renderingShadowPass(): Boolean = irisLoaded && IrisApiAccess.shadowPass()
}

private object IrisApiAccess {
    fun shadowPass(): Boolean = IrisApi.getInstance().isRenderingShadowPass
}
