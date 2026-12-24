package net.thebrokenscript.brokencore.api.debug.renderer

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.Direction
import net.thebrokenscript.brokencore.api.dsl.quaternion
import org.joml.Quaternionf
import org.joml.Vector3f

class DebugLineStrip(
    val position: Vector3f,
    val positions: List<Vector3f>,
    val quaternion: Quaternionf = Direction.UP.quaternion,
    var lineWidth: Double = 1.0,
    var r: Float = 1f,
    var g: Float = 0f,
    var b: Float = 0f
) {
    fun render(poseStack: PoseStack, buffer: MultiBufferSource) {

        poseStack.pushPose()
        poseStack.mulPose(quaternion)
        poseStack.translate(position.x, position.y, position.z)
        drawLines(poseStack, buffer)
        poseStack.popPose()
    }

    private fun drawLines(poseStack: PoseStack, buffer: MultiBufferSource) {
        val buf = buffer.getBuffer(RenderType.debugLineStrip(lineWidth))
        positions.forEach {
            buf.addVertex(poseStack.last(), it).setColor(r, g, b, 1f)

        }

    }
}