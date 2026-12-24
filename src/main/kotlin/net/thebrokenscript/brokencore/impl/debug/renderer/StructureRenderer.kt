package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.util.ARGB

object StructureRenderer : DebugRenderer(DebugOptions.STRUCTURES) {
    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        values.forEachChunk(DebugSubscriptions.STRUCTURES) { _, structures ->
            for ((box, pieces) in structures) {
                Gizmos.cuboid(
                    AABB.of(box), GizmoStyle.stroke(ARGB.colorFromFloat(1.0f, 1.0f, 1.0f, 1.0f))
                )

                for ((bbox, isStart) in pieces) {
                    if (isStart) {
                        Gizmos.cuboid(
                            AABB.of(bbox), GizmoStyle.stroke(ARGB.colorFromFloat(1.0f, 0.0f, 1.0f, 0.0f))
                        )
                    } else {
                        Gizmos.cuboid(
                            AABB.of(bbox), GizmoStyle.stroke(ARGB.colorFromFloat(1.0f, 0.0f, 0.0f, 1.0f))
                        )
                    }
                }
            }
        }
    }
}