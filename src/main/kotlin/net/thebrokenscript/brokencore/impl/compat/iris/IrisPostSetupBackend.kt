package net.thebrokenscript.brokencore.impl.compat.iris

import net.minecraft.client.renderer.ShaderInstance
import net.thebrokenscript.brokencore.api.client.shader.IrisTerrainShaderInfo
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import java.util.function.Supplier

interface IrisPostSetupBackend {
    fun mapSupplier(info: IrisTerrainShaderInfo, sup: Supplier<ShaderInstance>): Supplier<ShaderInstance>

    companion object {
        val instance by lazy {
            if (PlatformUtil.isModLoaded("iris")) ImplPostSetupBackend() else NoopPostSetupBackend()
        }
    }
}
