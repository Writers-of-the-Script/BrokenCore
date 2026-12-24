package net.thebrokenscript.brokencore.api.debug.renderer

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.world.phys.AABB

class DebugBoxOutline(
    val box: AABB, var lineWidth: Double = 1.0, var r: Float = 1f, var g: Float = 0f, var b: Float = 0f
) {
    fun render(poseStack: PoseStack, buffer: MultiBufferSource) {
        poseStack.pushPose()
        drawLines(poseStack, buffer)
        poseStack.popPose()
    }

    private fun drawLines(poseStack: PoseStack, buffer: MultiBufferSource) {
        val buf = buffer.getBuffer(RenderType.debugLineStrip(lineWidth))
        val mix = box.minX.toFloat()
        val miy = box.minY.toFloat()
        val miz = box.minZ.toFloat()
        val mxx = box.maxX.toFloat()
        val mxy = box.maxY.toFloat()
        val mxz = box.maxZ.toFloat()
        buf.addVertex(poseStack.last(), mix, miy, miz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mix, miy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mix, miy, miz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mxx, miy, miz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mxx, miy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mxx, miy, miz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mxx, mxy, miz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mxx, mxy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mxx, mxy, miz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mix, mxy, miz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mix, mxy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mix, mxy, miz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mix, miy, miz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mix, miy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mxx, miy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mxx, mxy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mix, mxy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(poseStack.last(), mix, miy, mxz).setColor(r, g, b, 1f)
    }
}