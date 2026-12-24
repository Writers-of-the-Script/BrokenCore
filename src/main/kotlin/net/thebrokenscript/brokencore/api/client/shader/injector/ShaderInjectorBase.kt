package net.thebrokenscript.brokencore.api.client.shader.injector

import net.irisshaders.iris.helpers.Tri
import net.minecraft.resources.ResourceLocation
import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.util.ParsinatorParserOutput
import org.joml.Matrix4f
import org.joml.Vector2f
import org.joml.Vector2i
import org.joml.Vector3f
import org.joml.Vector3i
import org.joml.Vector4f
import org.joml.Vector4i
import java.util.function.Consumer

sealed class ShaderInjectorBase(
    protected val modId: String,
    protected val type: ShaderType,
    val shaderLocation: String,
    val debug: Boolean
) {
    @JvmSynthetic internal lateinit var injectedUniforms: HashMap<String, Pair<UniformType, Any>>

    @JvmSynthetic internal lateinit var parsinator: Parsinator
    @JvmSynthetic internal lateinit var replaceFunc: (ParsinatorParserOutput) -> String
    @JvmSynthetic internal var buildFunc: (Builder.() -> (ParsinatorParserOutput) -> String)? = null
    @JvmSynthetic
    internal fun init() {
        replaceFunc = buildFunc!!(Builder(modId))
    }

    fun inject(string: String): String {
        val injected = parsinator.replace(string, replaceFunc)
        if (debug) println("mod '$modId' injected into '$shaderLocation'\nold\n\t$string\n\tnew$injected")
        return injected
    }

    fun forEachUniform(consumer: (name: String, type: UniformType, value: Any) -> Unit) {
        injectedUniforms.forEach { [string, pair] ->
            if (pair.first != UniformType.SAMPLER2D) consumer(string, pair.first, pair.second)
        }
    }
    fun forEachUniformWithSamplers(consumer: (name: String, type: UniformType, value: Any) -> Unit) {
        injectedUniforms.forEach { [string, pair] ->
            consumer(string, pair.first, pair.second)
        }
    }
    fun forEachSampler(consumer: (name: String) -> Unit) {
        injectedUniforms.forEach { [string, pair] ->
            if (pair.first == UniformType.SAMPLER2D) consumer(string)
        }
    }

    class Builder internal constructor(private val modId: String) {
        @JvmSynthetic
        internal val injectedUniforms = hashMapOf<String, Pair<UniformType, Any>>()

        fun addUniformInt(name: String, defaultValue: Int = 0): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.INT, defaultValue))
            return name
        }
        fun addUniformFloat(name: String, defaultValue: Float = 0f): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.FLOAT, defaultValue))
            return name
        }
        fun addUniformIntArray(name: String, defaultValue: IntArray): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.INT, defaultValue.copyOf()))
            return name
        }
        fun addUniformFloatArray(name: String, defaultValue: FloatArray): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.FLOAT, defaultValue.copyOf()))
            return name
        }
        fun addUniformIntArray(name: String, size: Int, defaultValue: Int = 0): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.INT, IntArray(size) {defaultValue}))
            return name
        }
        fun addUniformFloatArray(name: String, size: Int, defaultValue: Float = 0f): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.INT, FloatArray(size) {defaultValue}))
            return name
        }

        fun addUniformVec2(name: String, defaultValue: Vector2f = Vector2f(0f)): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.VEC2, Vector2f(defaultValue)))
            return name
        }
        fun addUniformVec3(name: String, defaultValue: Vector3f = Vector3f(0f)): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.VEC3, Vector3f(defaultValue)))
            return name
        }
        fun addUniformVec4(name: String, defaultValue: Vector4f = Vector4f(0f)): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.VEC4, Vector4f(defaultValue)))
            return name
        }
        fun addUniformIVec2(name: String, defaultValue: Vector2i = Vector2i(0)): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.VEC2, Vector2i(defaultValue)))
            return name
        }
        fun addUniformIVec3(name: String, defaultValue: Vector3i = Vector3i(0)): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.VEC3, Vector3i(defaultValue)))
            return name
        }
        fun addUniformIVec4(name: String, defaultValue: Vector4i = Vector4i(0)): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.VEC4, Vector4i(defaultValue)))
            return name
        }
        fun addUniformMat4(name: String, defaultValue: Matrix4f = Matrix4f().identity()): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.VEC4, Matrix4f(defaultValue)))
            return name
        }
        fun addSampler2D(name: String): String {
            val name = "${modId}_$name"
            injectedUniforms[name] = (Pair(UniformType.SAMPLER2D, 0))
            return name
        }
    }
}