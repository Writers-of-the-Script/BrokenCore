package net.thebrokenscript.brokencore.api.render.geo

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.MeshData
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.MC
import org.joml.Vector2f
import org.joml.Vector3f

open class TexturedQuad(
    val bl: TexturedVertex,
    val br: TexturedVertex,
    val tl: TexturedVertex,
    val tr: TexturedVertex
) : BakeableQuadGeo {
    fun collectQuads(dest: ArrayList<TexturedBakedQuad>, texture: ResourceLocation, direction: Direction) {
        dest.add(TexturedBakedQuad(this, texture, direction))
    }

    fun render(
        matricies: PoseStack,
        blockTexture: ResourceLocation,
        light: Int,
        index: Int,
        layer: RenderType,
        provider: MultiBufferSource,
        vertexFunction: VertexFunction?
    ) {
        RenderSystem.enableDepthTest()
        RenderSystem.disableCull()
        val atlas = MC.getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(blockTexture)

        val consumer = atlas.wrap(provider.getBuffer(layer))
        bl.render(matricies, consumer, light, index, vertexFunction)
        br.render(matricies, consumer, light, index, vertexFunction)
        tl.render(matricies, consumer, light, index + 1, vertexFunction)
        tr.render(matricies, consumer, light, index + 1, vertexFunction)

        tr.render(matricies, consumer, light, index, vertexFunction)
        tl.render(matricies, consumer, light, index, vertexFunction)
        br.render(matricies, consumer, light, index + 1, vertexFunction)
        bl.render(matricies, consumer, light, index + 1, vertexFunction)
        RenderSystem.disableDepthTest()
        RenderSystem.enableCull()
    }

    fun buffer(matrices: PoseStack, consumer: BufferBuilder, r: Float, g: Float, b: Float, a: Float): BufferBuilder {
        bl.render(matrices, consumer, r, g, b, a)
        tl.render(matrices, consumer, r, g, b, a)
        tr.render(matrices, consumer, r, g, b, a)
        br.render(matrices, consumer, r, g, b, a)
        return consumer
    }
    
    fun render(matrices: PoseStack, texture: ResourceLocation, light: Int, index: Int, vertexFunction: VertexFunction?) {
        RenderSystem.setShader(GameRenderer::getPositionColorTexLightmapShader)
        RenderSystem.setShaderTexture(0, texture)
        RenderSystem.enableBlend()
        RenderSystem.enableDepthTest()
        RenderSystem.disableCull()
        val consumer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP)

        bl.render(matrices, consumer, light, index, vertexFunction)
        tl.render(matrices, consumer, light, index + 1, vertexFunction)
        tr.render(matrices, consumer, light, index + 1, vertexFunction)
        br.render(matrices, consumer, light, index, vertexFunction)

        BufferUploader.draw(consumer.buildOrThrow())
        RenderSystem.disableDepthTest()
        RenderSystem.enableCull()
    }

    override fun toString(): String {
        return "TexturedQuad{" +
                "bl=" + bl +
                ", br=" + br +
                ", tl=" + tl +
                ", tr=" + tr +
                '}'
    }

    companion object {
        fun createVerticalX(size: Vector2f, u: Vector2f, v: Vector2f, ofs: Vector3f): TexturedQuad {
            val bl = TexturedVertex(ofs, Vector2f(u.x, v.x))
            val br = TexturedVertex(Vector3f(size.x, 0f, 0f).add(ofs), Vector2f(u.y, v.x))
            val tl = TexturedVertex(Vector3f(0f, size.y, 0f).add(ofs), Vector2f(u.x, v.y))
            val tr = TexturedVertex(Vector3f(size.x, size.y, 0f).add(ofs), Vector2f(u.y, v.y))
            return TexturedQuad(bl, br, tl, tr)
        }

        fun createVerticalZ(size: Vector2f, u: Vector2f, v: Vector2f, ofs: Vector3f): TexturedQuad {
            val bl = TexturedVertex(ofs, Vector2f(u.x, v.x))
            val br = TexturedVertex(Vector3f(0f, 0f, size.x).add(ofs), Vector2f(u.y, v.x))
            val tl = TexturedVertex(Vector3f(0f, size.y, 0f).add(ofs), Vector2f(u.x, v.y))
            val tr = TexturedVertex(Vector3f(0f, size.y, size.x).add(ofs), Vector2f(u.y, v.y))

            return TexturedQuad(bl, br, tl, tr)
        }

        fun createHorizontal(size: Vector2f, u: Vector2f, v: Vector2f, ofs: Vector3f): TexturedQuad {
            val bl = TexturedVertex(ofs, Vector2f(u.x, v.x))
            val br = TexturedVertex(Vector3f(size.x, 0f, 0f).add(ofs), Vector2f(u.y, v.x))
            val tl = TexturedVertex(Vector3f(0f, 0f, size.y).add(ofs), Vector2f(u.x, v.y))
            val tr = TexturedVertex(Vector3f(size.x, 0f, size.y).add(ofs), Vector2f(u.y, v.y))
            return TexturedQuad(bl, br, tl, tr)
        }

        fun createVerticalX(size: Vector2f, u: Vector2f, v: Vector2f, depth_ofs: Float): TexturedQuad {
            val bl = TexturedVertex(Vector3f(0f, 0f, depth_ofs), Vector2f(u.x, v.x))
            val br = TexturedVertex(Vector3f(size.x, 0f, depth_ofs), Vector2f(u.y, v.x))
            val tl = TexturedVertex(Vector3f(0f, size.y, depth_ofs), Vector2f(u.x, v.y))
            val tr = TexturedVertex(Vector3f(size.x, size.y, depth_ofs), Vector2f(u.y, v.y))
            return TexturedQuad(bl, br, tl, tr)
        }

        fun createVerticalZ(size: Vector2f, u: Vector2f, v: Vector2f, depth_ofs: Float): TexturedQuad {
            val bl = TexturedVertex(Vector3f(depth_ofs, 0f, 0f), Vector2f(u.x, v.x))
            val br = TexturedVertex(Vector3f(depth_ofs, 0f, size.x), Vector2f(u.y, v.x))
            val tl = TexturedVertex(Vector3f(depth_ofs, size.y, 0f), Vector2f(u.x, v.y))
            val tr = TexturedVertex(Vector3f(depth_ofs, size.y, size.x), Vector2f(u.y, v.y))
            return TexturedQuad(bl, br, tl, tr)
        }

        fun createHorizontal(size: Vector2f, u: Vector2f, v: Vector2f, depth_ofs: Float): TexturedQuad {
            val bl = TexturedVertex(Vector3f(0f, depth_ofs, 0f), Vector2f(u.x, v.x))
            val br = TexturedVertex(Vector3f(size.x, depth_ofs, 0f), Vector2f(u.y, v.x))
            val tl = TexturedVertex(Vector3f(0f, depth_ofs, size.y), Vector2f(u.x, v.y))
            val tr = TexturedVertex(Vector3f(size.x, depth_ofs, size.y), Vector2f(u.y, v.y))
            return TexturedQuad(bl, br, tl, tr)
        }
    }
}
