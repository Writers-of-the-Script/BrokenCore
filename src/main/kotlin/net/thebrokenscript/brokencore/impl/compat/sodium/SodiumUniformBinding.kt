package net.thebrokenscript.brokencore.impl.compat.sodium

import net.caffeinemc.mods.sodium.client.gl.shader.uniform.*
import net.caffeinemc.mods.sodium.client.render.chunk.shader.ShaderBindingContext
import net.thebrokenscript.brokencore.impl.client.uniforms.UniformDesc

class SodiumUniformBinding(private val desc: UniformDesc, cx: ShaderBindingContext) {
    private val uniform: GlUniform<*>? = when (desc) {
        is UniformDesc.F -> cx.bindUniformOptional(desc.name, ::GlUniformFloat)
        is UniformDesc.V2 -> cx.bindUniformOptional(desc.name, ::GlUniformFloat2v)
        is UniformDesc.V3 -> cx.bindUniformOptional(desc.name, ::GlUniformFloat3v)
        is UniformDesc.V4 -> cx.bindUniformOptional(desc.name, ::GlUniformFloat4v)
        is UniformDesc.M4 -> cx.bindUniformOptional(desc.name, ::GlUniformMatrix4f)
        is UniformDesc.I -> cx.bindUniformOptional(desc.name, ::GlUniformInt)
    }

    fun set() {
        when (desc) {
            is UniformDesc.F -> (uniform as GlUniformFloat?)?.set(desc.get())
            is UniformDesc.V2 -> desc.get().let { (uniform as GlUniformFloat2v?)?.set(it.x(), it.y()) }
            is UniformDesc.V3 -> desc.get().let { (uniform as GlUniformFloat3v?)?.set(it.x(), it.y(), it.z()) }
            is UniformDesc.V4 -> desc
                .get()
                .let { (uniform as GlUniformFloat4v?)?.set(floatArrayOf(it.x(), it.y(), it.z(), it.w())) }

            is UniformDesc.M4 -> (uniform as GlUniformMatrix4f?)?.set(desc.get())
            is UniformDesc.I -> (uniform as GlUniformInt?)?.set(desc.get())
        }
    }
}