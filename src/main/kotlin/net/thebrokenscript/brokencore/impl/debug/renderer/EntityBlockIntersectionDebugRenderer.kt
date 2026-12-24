package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions

object EntityBlockIntersectionDebugRenderer : DebugRenderer(DebugOptions.ENTITY_BLOCK_INTERSECTIONS) {
    private const val PADDING = 0.02f

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        values.forEachBlock(DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS) { pos, type ->
            Gizmos.cuboid(pos, PADDING, GizmoStyle.fill(type.color))
        }
    }
}