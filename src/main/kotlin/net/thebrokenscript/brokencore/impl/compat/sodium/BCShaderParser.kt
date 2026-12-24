package net.thebrokenscript.brokencore.impl.compat.sodium

import net.caffeinemc.mods.sodium.client.gl.shader.ShaderConstants
import net.minecraft.resources.ResourceLocation
import java.io.IOException
import java.util.regex.Pattern

object BCShaderParser {
    private val IMPORT_PATTERN: Pattern = Pattern.compile("#import <(?<namespace>.*):(?<path>.*)>")

    fun parseShaderLegacy(src: String, constants: ShaderConstants?): String {
        val lines = parseShaderLegacy(src)

        if (constants != null) lines.addAll(1, constants.defineStrings)

        return lines.joinToString("\n")
    }

    fun parseShaderLegacy(src: String): MutableList<String> {
        val builder = mutableListOf<String>()

        try {
            for (line in src.lines()) {
                if (line.startsWith("#import")) {
                    builder.addAll(resolveImport(line))
                } else {
                    builder.add(line)
                }
            }

            return builder
        } catch (e: IOException) {
            throw RuntimeException("Failed to read shader sources", e)
        }
    }

    private fun resolveImport(line: String): MutableList<String> {
        val matcher = IMPORT_PATTERN.matcher(line)

        require(matcher.matches()) { "Malformed import statement (expected format: $IMPORT_PATTERN)" }

        val namespace = matcher.group("namespace")
        val path = matcher.group("path")
        val name = ResourceLocation.fromNamespaceAndPath(namespace, path)
        val source = BCShaderLoader.getShaderSource(name)

        return parseShaderLegacy(source)
    }
}