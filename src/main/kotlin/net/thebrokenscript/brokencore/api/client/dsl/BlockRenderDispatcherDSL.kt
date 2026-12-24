@file:JvmName("BlockRenderDispatcherUtil")

package net.thebrokenscript.brokencore.api.client.dsl

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.block.BlockRenderDispatcher
import net.minecraft.client.renderer.block.model.BakedQuad
import net.minecraft.core.Direction
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.global.WHITE
import org.joml.Matrix4f
import org.joml.Vector3f


fun BlockRenderDispatcher.renderBlockState(consumer: VertexConsumer, state: BlockState, at: Vector3f, color: Int = WHITE, light: Int = LightTexture.FULL_BRIGHT) =
    renderBlockState(consumer, state, PoseStack().apply {
        translate(at.x, at.y, at.z)
    }, color, light)

fun BlockRenderDispatcher.renderBlockState(consumer: VertexConsumer, state: BlockState, matrices: Matrix4f, color: Int = WHITE, light: Int = LightTexture.FULL_BRIGHT) =
    renderBlockState(consumer, state, PoseStack().apply {
        mulPose(matrices)
    }, color, light)

fun BlockRenderDispatcher.renderBlockState(consumer: VertexConsumer, state: BlockState, matrices: PoseStack, color: Int = WHITE, light: Int = LightTexture.FULL_BRIGHT) {
    val model = getBlockModel(state)
    fun renderQuad(quad: BakedQuad) {
        val verts = quad.vertices
        val normal = matrices.last().transformNormal(
            Vector3f(
                quad.getDirection().normal.x.toFloat(),
                quad.getDirection().normal.y.toFloat(),
                quad.getDirection().normal.z.toFloat()
            ), Vector3f()
        )

        repeat(4) {
            val s = it * 8
            val x = Float.fromBits(verts[s])
            val y = Float.fromBits(verts[s + 1])
            val z = Float.fromBits(verts[s + 2])
            val u = Float.fromBits(verts[s + 4])
            val v = Float.fromBits(verts[s + 5])
            val pos = matrices.last().pose().transformPosition(Vector3f(x, y, z))
            consumer.addVertex(pos.x, pos.y, pos.z, color, u, v, 0, light, normal.x, normal.y, normal.z)
        }
    }
    for (dir in Direction.entries) {
        model.getQuads(state, dir, RandomSource.create(42)).forEach { quad ->
            renderQuad(quad)
        }
    }
    model.getQuads(state, null, RandomSource.create(42)).forEach { quad ->
        renderQuad(quad)
    }
}