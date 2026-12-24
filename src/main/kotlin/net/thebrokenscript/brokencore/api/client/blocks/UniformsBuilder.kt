package net.thebrokenscript.brokencore.api.client.blocks

import net.thebrokenscript.brokencore.impl.client.uniforms.UniformDesc
import org.joml.Matrix4f
import org.joml.Vector2fc
import org.joml.Vector3fc
import org.joml.Vector4fc

class UniformsBuilder {
    private val list = mutableListOf<UniformDesc>()

    fun float(name: String, get: () -> Float) { list += UniformDesc.F(name, get) }
    fun vector2f(name: String, get: () -> Vector2fc) { list += UniformDesc.V2(name, get) }
    fun vector3f(name: String, get: () -> Vector3fc) { list += UniformDesc.V3(name, get) }
    fun vector4f(name: String, get: () -> Vector4fc) { list += UniformDesc.V4(name, get) }
    fun matrix4f(name: String, get: () -> Matrix4f) { list += UniformDesc.M4(name, get) }
    fun int(name: String, get: () -> Int) { list += UniformDesc.I(name, false, get) }
    fun sampler(name: String, get: () -> Int) { list += UniformDesc.I(name, true, get) }

    fun build(): List<UniformDesc> = list.toList()
}
