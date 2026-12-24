package net.thebrokenscript.brokencore.api.client.util

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.util.math.clamp
import org.joml.Matrix4f
import org.joml.Vector3f
import kotlin.math.atan2
import kotlin.math.sqrt

object Billboarder {
    fun withCameraRotation(poseStack: PoseStack) {
        val cam = MC.gameRenderer.mainCamera

        if (cam != null) {
            poseStack.mulPose(Axis.YP.rotation(cam.yRot * 0.017453292f))
            poseStack.mulPose(Axis.XP.rotation(-cam.xRot * 0.017453292f))
        }
    }
    fun withCameraRotation(mat4: Matrix4f) {
        val cam = MC.gameRenderer.mainCamera

        if (cam != null) {
            mat4.rotate(Axis.YP.rotation(cam.yRot * 0.017453292f))
            mat4.rotate(Axis.XP.rotation(-cam.xRot * 0.017453292f))
        }
    }
    fun withRotationTo(poseStack: PoseStack, from: Vector3f, to: Vector3f) {
        val pitch = getPitchToward(from, to).clamp(-0.5f, 0.5f)
        val yaw = getYawToward(from, to)

        poseStack.mulPose(Axis.YP.rotation(-yaw))
        poseStack.mulPose(Axis.XP.rotation(pitch))
    }

    fun withHorizRotationTo(poseStack: PoseStack, from: Vector3f, to: Vector3f) {
        val cam = MC.gameRenderer.mainCamera

        if (cam != null) {
            val yaw = getYawToward(from, to)

            poseStack.mulPose(Axis.YP.rotation(-yaw))
        }
    }

    fun getPitchToward(origin: Vector3f, to: Vector3f): Float {
        val dx = (origin.x - to.x).toDouble()
        val dy = (origin.y - to.y).toDouble()
        val dz = (origin.z - to.z).toDouble()
        val horizontalDistance = sqrt(dx * dx + dz * dz)

        return -atan2(dy, horizontalDistance).toFloat()
    }

    fun getYawToward(origin: Vector3f, to: Vector3f): Float {
        val dx = (origin.x - to.x).toDouble()
        val dz = (origin.z - to.z).toDouble()
        return (atan2(dz, dx) - (Math.PI / 2)).toFloat()
    }
}