package net.thebrokenscript.brokencore.api.render.geo

import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.LightTexture
import org.joml.Vector2f
import org.joml.Vector3f

@JvmRecord
data class TexturedVertex(val position: Vector3f, val uv: Vector2f) {
    fun render(
        matrices: PoseStack,
        consumer: VertexConsumer,
        light: Int,
        index: Int,
        vertexFunction: VertexFunction?
    ) {
        var ofs = Vector3f(0f)
        if (vertexFunction != null) {
            ofs = vertexFunction.run(index)
        }
        consumer.addVertex(
            matrices.last().pose(),
            position.x + ofs.x,
            position.y + ofs.y,
            position.z + ofs.z
        ).setColor(1f, 1f, 1f, 1f).setUv(uv.x, uv.y).setOverlay(0).setNormal(0f, 0f, 0f).setLight(light)
    }

    fun render(matrices: PoseStack, consumer: BufferBuilder, r: Float, g: Float, b: Float, a: Float) {
        consumer.addVertex(
            matrices.last().pose(),
            position.x,
            position.y,
            position.z
        ).setColor(r,g,b,a).setUv(uv.x, uv.y).setOverlay(0).setNormal(0f, 0f, 0f).setLight(LightTexture.FULL_BRIGHT)
    }


    fun render(matrices: PoseStack, consumer: BufferBuilder, light: Int, index: Int, vertexFunction: VertexFunction?) {
        var ofs = Vector3f(0f)
        if (vertexFunction != null) {
            ofs = vertexFunction.run(index)
        }

        consumer.addVertex(
            matrices.last().pose(),
            position.x + ofs.x,
            position.y + ofs.y,
            position.z + ofs.z
        ).setColor(1f, 1f, 1f, 1f).setUv(uv.x, uv.y).setOverlay(0).setNormal(0f, 0f, 0f).setLight(light)
    }

    fun render(
        matrices: PoseStack,
        consumer: BufferBuilder,
        light: Int,
        index: Int,
        vertexFunction: TexturedVertexFunction
    ) {
        val vec = vertexFunction.run(index)
        val ofs = vec.position
        val uvOfs = vec.uv
        consumer.addVertex(
            matrices.last().pose(),
            position.x + ofs.x,
            position.y + ofs.y,
            position.z + ofs.z
        ).setColor(1f, 1f, 1f, 1f).setUv(uv.x + uvOfs.x, uv.y + uvOfs.y).setLight(light)
    }

    override fun toString(): String {
        return "Position:" + position.x + "|" + position.y + "|" + position.z + " UV:" + uv.x + "|" + uv.y
    }
}
