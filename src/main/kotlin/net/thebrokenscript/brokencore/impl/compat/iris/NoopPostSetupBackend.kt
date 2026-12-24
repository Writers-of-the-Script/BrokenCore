package net.thebrokenscript.brokencore.impl.compat.iris

import net.minecraft.client.renderer.ShaderInstance
import net.thebrokenscript.brokencore.api.client.shader.IrisTerrainShaderInfo
import java.util.function.Supplier

class NoopPostSetupBackend : IrisPostSetupBackend {
    override fun mapSupplier(
        info: IrisTerrainShaderInfo,
        sup: Supplier<ShaderInstance>
    ): Supplier<ShaderInstance> {
        return sup
    }
}