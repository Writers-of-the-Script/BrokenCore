package net.thebrokenscript.brokencore.api.debug.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.api.collision.OBB
import net.thebrokenscript.brokencore.api.dsl.toFloat
import org.joml.AxisAngle4f
import org.joml.Quaternionf
import org.joml.Vector3d
import kotlin.math.PI

class DebugObbOutline(
    val box: OBB, var lineWidth: Double = 1.0, var r: Float = 1f, var g: Float = 0f, var b: Float = 0f
) {
    fun render(poseStack: PoseStack, buffer: MultiBufferSource) {
        poseStack.pushPose()
        drawLines(poseStack, buffer)
        poseStack.popPose()
    }

    private fun drawLines(poseStack: PoseStack, buffer: MultiBufferSource) {
        val buf = buffer.getBuffer(RenderType.debugLineStrip(lineWidth))
        val center = box.center.toFloat()
        poseStack.pushPose()
//        poseStack.mulPose(Axis.XP.rotation((PI  * box.upF.x).toFloat()))
    //    poseStack.mulPose(Axis.YP.rotation((PI * box.upF.y).toFloat()))
        poseStack.translate(center.x, center.y, center.z)
        poseStack.mulPose(Quaternionf(box.quaternionF))
        poseStack.translate(-center.x, -center.y, -center.z)
        val pose = poseStack.last()


        val mix = box.minX.toFloat()
        val miy = box.minY.toFloat()
        val miz = box.minZ.toFloat()
        val mxx = box.maxX.toFloat()
        val mxy = box.maxY.toFloat()
        val mxz = box.maxZ.toFloat()
        
        buf.addVertex(pose, mix, miy, miz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mix, miy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mix, miy, miz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mxx, miy, miz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mxx, miy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mxx, miy, miz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mxx, mxy, miz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mxx, mxy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mxx, mxy, miz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mix, mxy, miz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mix, mxy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mix, mxy, miz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mix, miy, miz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mix, miy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mxx, miy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mxx, mxy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mix, mxy, mxz).setColor(r, g, b, 1f)
        buf.addVertex(pose, mix, miy, mxz).setColor(r, g, b, 1f)
        poseStack.popPose()
    }
}