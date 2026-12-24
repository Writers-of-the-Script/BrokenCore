package net.thebrokenscript.brokencore.impl.debug.renderer

import com.google.common.collect.ImmutableList
import net.minecraft.Util
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos

object CollisionBoxRenderer : DebugRenderer(DebugOptions.COLLISION_BOXES) {
    private var lastUpdateTime = Double.MIN_VALUE
    private var shapes = mutableListOf<VoxelShape>()

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val time = Util.getNanos().toDouble()

        if (time - lastUpdateTime > 1.0E8) {
            lastUpdateTime = time

            val cameraEntity = minecraft.getCameraEntity()

            if (cameraEntity != null) shapes = ImmutableList.copyOf(
                cameraEntity.level().getCollisions(cameraEntity, cameraEntity.boundingBox.inflate(6.0))
            )
        }

        for (shape in shapes) {
            val style = GizmoStyle.stroke(-1)

            for (aabb in shape.toAabbs()) {
                Gizmos.cuboid(aabb, style)
            }
        }
    }
}