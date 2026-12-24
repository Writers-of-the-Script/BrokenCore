package net.thebrokenscript.brokencore.impl.debug.gizmos.rendering

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.Tesselator
import net.minecraft.client.Camera
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
import org.joml.Quaternionf

class CameraRenderState(
    var blockPos: BlockPos,
    var pos: Vec3,
    var xRot: Float,
    var yRot: Float,
    var initialized: Boolean,
    var orientation: Quaternionf,
    var projectionMatrix: Matrix4f,
    val tesselator: Tesselator
) {
    companion object {
        fun create(camera: Camera, tesselator: Tesselator) = CameraRenderState(
            camera.blockPosition,
            camera.position,
            camera.xRot,
            camera.yRot,
            camera.isInitialized,
            camera.rotation(),
            RenderSystem.getProjectionMatrix(),
            tesselator
        )
    }
}
