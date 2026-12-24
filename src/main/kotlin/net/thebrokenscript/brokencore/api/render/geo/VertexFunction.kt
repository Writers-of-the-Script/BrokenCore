package net.thebrokenscript.brokencore.api.render.geo

import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import org.joml.Vector3f

class VertexFunction(val func: (Int) -> Vector3f) {
    fun run() = func(0)
    fun run(index: Int) = func(index)
}

@JvmRecord
data class TexturedVertexFunction(val func: (Int) -> TexturedVertex) {
    fun run() = func(0)
    fun run(index: Int) = func(index)
}
data class TexturedBakedQuad(val quad: TexturedQuad, val sprite: ResourceLocation, val side: Direction)