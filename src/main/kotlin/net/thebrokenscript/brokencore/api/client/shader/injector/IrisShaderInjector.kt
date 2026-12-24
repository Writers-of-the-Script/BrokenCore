package net.thebrokenscript.brokencore.api.client.shader.injector

import net.irisshaders.iris.pipeline.transform.PatchShaderType
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable


class IrisShaderInjector internal constructor(
    modId: String,
    sodium: Boolean,
    shaderType: ShaderType,
    shaderLocation: String,
    debug: Boolean
): ShaderInjectorBase(modId, shaderType, shaderLocation, debug) {



    companion object {
        @JvmStatic
        fun replaceVanilla(name: String, vertex: String, fragment: String, map: CallbackInfoReturnable<Map<PatchShaderType, String>>) {

        }
        @JvmStatic
        fun replaceSodium(name: String, vertex: String, fragment: String, map: CallbackInfoReturnable<Map<PatchShaderType, String>>) {

        }
    }

}