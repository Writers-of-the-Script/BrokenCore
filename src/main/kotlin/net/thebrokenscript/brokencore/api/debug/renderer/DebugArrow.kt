package net.thebrokenscript.brokencore.api.debug.renderer

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.Direction
import net.thebrokenscript.brokencore.api.dsl.quaternion
import org.joml.Quaternionf
import org.joml.Quaternionfc
import org.joml.Vector3f

class DebugArrow(
    val position: Vector3f,
    val quaternion: Quaternionfc = Direction.UP.quaternion,
    var scale: Float = 1f,
    var lineWidth: Double = 1.0,
    var r: Float = 1f,
    var g: Float = 0f,
    var b: Float = 0f
) {
    fun render(poseStack: PoseStack, buffer: MultiBufferSource) {

        poseStack.pushPose()
        poseStack.translate(position.x, position.y, position.z)
        poseStack.mulPose(Quaternionf(quaternion))
        drawLines(poseStack, buffer)
        poseStack.popPose()
    }

    private fun drawLines(poseStack: PoseStack, buffer: MultiBufferSource) {
        val buf = buffer.getBuffer(RenderType.debugLineStrip(lineWidth))
        buf.addVertex(poseStack.last(), 0f, -scale, 0f).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), 0f, scale, 0f).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), scale * 0.5f, scale * 0.33f, 0f).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), 0f, scale, 0f).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), scale * -0.5f, scale * 0.33f, 0f).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), 0f, scale, 0f).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), 0f, scale * 0.33f, scale * -0.5f).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), 0f, scale, 0f).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), 0f, scale * 0.33f, scale * 0.5f).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), 0f, scale, 0f).setColor(r, g, b, 1f)
    }
}