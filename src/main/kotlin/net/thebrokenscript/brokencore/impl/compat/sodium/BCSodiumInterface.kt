package net.thebrokenscript.brokencore.impl.compat.sodium

import net.caffeinemc.mods.sodium.client.gl.shader.GlShader
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderConstants
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderParser
import net.caffeinemc.mods.sodium.client.gl.shader.ShaderType
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.impl.compat.sodium.BCShaderLoader.getShaderSource

object BCSodiumInterface {
    internal val shaderApi: ShaderApi by lazy { detectShaderApi() }

    internal sealed interface ShaderApi {
        fun load(type: ShaderType, name: ResourceLocation, constants: ShaderConstants): GlShader
    }

    private object LegacyApi : ShaderApi {
        private val glShaderCtor = GlShader::class.java
            .getConstructor(ShaderType::class.java, ResourceLocation::class.java, String::class.java)

        override fun load(type: ShaderType, name: ResourceLocation, constants: ShaderConstants): GlShader {
            val src = getShaderSource(name)
            val parsed = BCShaderParser.parseShaderLegacy(src, constants)
            return glShaderCtor.newInstance(type, name, parsed)
        }
    }

    private object ModernApi : ShaderApi {
        private val parsedShaderClass = Class.forName("net.caffeinemc.mods.sodium.client.gl.shader.ShaderParser\$ParsedShader")
        private val parseMethod = ShaderParser::class.java
            .getMethod("parseShader", String::class.java, ShaderConstants::class.java)
        private val glShaderCtor = GlShader::class.java
            .getConstructor(ShaderType::class.java, ResourceLocation::class.java, parsedShaderClass)

        override fun load(type: ShaderType, name: ResourceLocation, constants: ShaderConstants): GlShader {
            val src = getShaderSource(name)
            val parsed = parseMethod.invoke(null, src, constants)
            return glShaderCtor.newInstance(type, name, parsed)
        }
    }

    private fun detectShaderApi(): ShaderApi {
        return try {
            Class.forName("net.caffeinemc.mods.sodium.client.gl.shader.ShaderParser\$ParsedShader")
            ModernApi
        } catch (_: ClassNotFoundException) {
            LegacyApi
        }
    }
}