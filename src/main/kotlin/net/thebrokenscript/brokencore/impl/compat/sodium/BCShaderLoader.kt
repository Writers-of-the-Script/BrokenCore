package net.thebrokenscript.brokencore.impl.compat.sodium

import net.caffeinemc.mods.sodium.client.gl.shader.GlShader
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderConstants
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderType
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.MC
import org.apache.commons.io.IOUtils
import java.io.IOException
import java.nio.charset.StandardCharsets
import kotlin.jvm.optionals.getOrNull

object BCShaderLoader {
    @JvmStatic
    fun loadShader(
        type: ShaderType,
        name: ResourceLocation,
        constants: ShaderConstants
    ): GlShader = BCSodiumInterface.shaderApi.load(type, name, constants)

    @JvmStatic
    fun getShader(name: ResourceLocation) = BCShaderParser.parseShaderLegacy(getShaderSource(name), null)

    @JvmStatic
    fun getShaderSource(name: ResourceLocation): String {
        val resource = MC.resourceManager.getResource(name.withPrefix("shaders/")).getOrNull()

        require(resource != null) {
            "Shader not found: $name"
        }

        try {
            resource.open().use {
                if (it == null) {
                    throw RuntimeException("Shader not found: $name")
                } else {
                    return IOUtils.toString(it, StandardCharsets.UTF_8)
                }
            }
        } catch (e: IOException) {
            throw RuntimeException("Failed to read shader source for $name", e)
        }
    }

    @JvmField
    val irisVertexPatches = mutableListOf<(String) -> String>()

    @JvmStatic
    @JvmOverloads
    fun patchIris(source: String, vertex: Boolean = false): String {
        var s = source.replace("u_ProjectionMatrix", "iris_ProjectionMatrix")
            .replace("u_ModelViewMatrix", "iris_ModelViewMatrix")
        if (vertex) for (patch in irisVertexPatches) s = patch(s)
        return s
    }
}