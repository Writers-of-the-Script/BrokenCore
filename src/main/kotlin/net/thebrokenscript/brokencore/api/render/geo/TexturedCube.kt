package net.thebrokenscript.brokencore.api.render.geo

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.MeshData
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import org.joml.Vector2f
import java.util.function.Function

@JvmRecord
data class TexturedCube(
    val t: TexturedQuad,
    val b: TexturedQuad,
    val n: TexturedQuad,
    val s: TexturedQuad,
    val e: TexturedQuad,
    val w: TexturedQuad
) : BakeableQuadGeo {
    enum class CubeSide(val func: Function<TexturedCube, TexturedQuad>) {
        U(Function { cube: TexturedCube -> cube.t }),
        D(Function { cube: TexturedCube -> cube.b }),
        N(Function { cube: TexturedCube -> cube.n }),
        S(Function { cube: TexturedCube -> cube.s }),
        E(Function { cube: TexturedCube -> cube.e }),
        W(Function { cube: TexturedCube -> cube.w })
    }

    override fun collectQuads(dest: ArrayList<TexturedBakedQuad>, texture: ResourceLocation) {
        t.collectQuads(dest, texture, Direction.UP)
        b.collectQuads(dest, texture, Direction.DOWN)
        n.collectQuads(dest, texture, Direction.NORTH)
        s.collectQuads(dest, texture, Direction.SOUTH)
        e.collectQuads(dest, texture, Direction.EAST)
        w.collectQuads(dest, texture, Direction.WEST)
    }

    fun render(matrices: PoseStack, texture: ResourceLocation, light: Int, index: Int, vertexFunction: VertexFunction?) {
        t.render(matrices, texture, light, index, vertexFunction)
        b.render(matrices, texture, light, index, vertexFunction)
        n.render(matrices, texture, light, index, vertexFunction)
        s.render(matrices, texture, light, index, vertexFunction)
        e.render(matrices, texture, light, index, vertexFunction)
        w.render(matrices, texture, light, index, vertexFunction)
    }

    fun render(
        matrices: PoseStack,
        blockTexture: ResourceLocation,
        consumer: MultiBufferSource,
        layer: RenderType,
        light: Int,
        index: Int,
        vertexFunction: VertexFunction?
    ) {
        t.render(matrices, blockTexture, light, index, layer, consumer, vertexFunction)
        b.render(matrices, blockTexture, light, index, layer, consumer, vertexFunction)
        n.render(matrices, blockTexture, light, index, layer, consumer, vertexFunction)
        s.render(matrices, blockTexture, light, index, layer, consumer, vertexFunction)
        e.render(matrices, blockTexture, light, index, layer, consumer, vertexFunction)
        w.render(matrices, blockTexture, light, index, layer, consumer, vertexFunction)
    }

    fun buffer(matrices: PoseStack, format: VertexFormat, r: Float, g: Float, b: Float, a: Float): MeshData {
        val consumer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, format)
        t.buffer(matrices, consumer, r, g, b, a)
        this.b.buffer(matrices, consumer, r, g, b, a)
        n.buffer(matrices, consumer, r, g, b, a)
        s.buffer(matrices, consumer, r, g, b, a)
        e.buffer(matrices, consumer, r, g, b, a)
        w.buffer(matrices, consumer, r, g, b, a)
        return consumer.buildOrThrow()
    }


    companion object {
        fun oneTextureBlockCentered(): TexturedCube {
            val t: TexturedQuad = TexturedQuad.createHorizontal(
                Vector2f(0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                0.5f
            )
            val b: TexturedQuad = TexturedQuad.createHorizontal(
                Vector2f(0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                0f
            )
            val n: TexturedQuad = TexturedQuad.createVerticalZ(
                Vector2f(0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                0f
            )
            val s: TexturedQuad = TexturedQuad.createVerticalZ(
                Vector2f(0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                0.5f
            )
            val e: TexturedQuad = TexturedQuad.createVerticalX(
                Vector2f(0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                0f
            )
            val w: TexturedQuad = TexturedQuad.createVerticalX(
                Vector2f(0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                Vector2f(-0.5f, 0.5f),
                0.5f
            )
            return TexturedCube(t, b, n, s, e, w)
        }


        fun oneTextureBlock(): TexturedCube {
            val t: TexturedQuad =
                TexturedQuad.createHorizontal(Vector2f(1f, 1f), Vector2f(0f, 1f), Vector2f(0f, 1f), 1f)
            val b: TexturedQuad =
                TexturedQuad.createHorizontal(Vector2f(1f, 1f), Vector2f(0f, 1f), Vector2f(0f, 1f), 0f)
            val n: TexturedQuad =
                TexturedQuad.createVerticalZ(Vector2f(1f, 1f), Vector2f(0f, 1f), Vector2f(0f, 1f), 0f)
            val s: TexturedQuad =
                TexturedQuad.createVerticalZ(Vector2f(1f, 1f), Vector2f(0f, 1f), Vector2f(0f, 1f), 1f)
            val e: TexturedQuad =
                TexturedQuad.createVerticalX(Vector2f(1f, 1f), Vector2f(0f, 1f), Vector2f(0f, 1f), 0f)
            val w: TexturedQuad =
                TexturedQuad.createVerticalX(Vector2f(1f, 1f), Vector2f(0f, 1f), Vector2f(0f, 1f), 1f)
            return TexturedCube(t, b, n, s, e, w)
        }
    }
}
