package net.thebrokenscript.brokencore.impl.client.uniforms

import com.mojang.blaze3d.shaders.Uniform
import net.minecraft.client.renderer.ShaderInstance

class VanillaUniformBinding(private val desc: UniformDesc) {
    private var uniform: Uniform? = null

    fun bind(shader: ShaderInstance) {
        uniform = shader.getUniform(desc.name)
    }

    fun set() {
        val u = uniform ?: return
        when (desc) {
            is UniformDesc.F  -> u.set(desc.get())
            is UniformDesc.V2 -> desc.get().let { u.set(it.x(), it.y()) }
            is UniformDesc.V3 -> desc.get().let { u.set(it.x(), it.y(), it.z()) }
            is UniformDesc.V4 -> desc.get().let { u.set(it.x(), it.y(), it.z(), it.w()) }
            is UniformDesc.M4 -> u.set(desc.get())
            is UniformDesc.I -> u.set(desc.get())
        }
    }
}