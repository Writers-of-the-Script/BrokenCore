package net.thebrokenscript.brokencore.api.client.shader.injector


class CoreShaderInjector internal constructor(
    modId: String,
    shaderType: ShaderType,
    shaderLocation: String,
    debug: Boolean
): ShaderInjectorBase(modId, shaderType, shaderLocation, debug)