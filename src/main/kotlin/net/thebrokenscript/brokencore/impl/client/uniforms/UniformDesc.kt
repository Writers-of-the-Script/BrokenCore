package net.thebrokenscript.brokencore.impl.client.uniforms

import org.joml.Matrix4f
import org.joml.Vector2fc
import org.joml.Vector3fc
import org.joml.Vector4fc

sealed class UniformDesc(val name: String) {
    class F(name: String, val get: () -> Float) : UniformDesc(name)
    class V2(name: String, val get: () -> Vector2fc) : UniformDesc(name)
    class V3(name: String, val get: () -> Vector3fc) : UniformDesc(name)
    class V4(name: String, val get: () -> Vector4fc) : UniformDesc(name)
    class M4(name: String, val get: () -> Matrix4f) : UniformDesc(name)
    class I(name: String, internal val isSampler: Boolean, internal val get: () -> Int) : UniformDesc(name)
}