package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo.Style
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.util.ARGB

object GameEventListenerRenderer : DebugRenderer(DebugOptions.GAME_EVENT_LISTENERS) {
    private const val BOX_HEIGHT = 1.0

    private fun forEachListener(debugValues: DebugValueAccess, visitor: ListenerVisitor) {
        debugValues.forEachBlock(DebugSubscriptions.GAME_EVENT_LISTENERS) { blockPos, listener ->
            visitor.accept(Vec3.atCenterOf(blockPos), listener.listenerRadius)
        }

        debugValues.forEachEntity(DebugSubscriptions.GAME_EVENT_LISTENERS) { entity, listener ->
            visitor.accept(entity.position(), listener.listenerRadius)
        }
    }

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        forEachListener(values) { origin, radius ->
            val size = radius * 2.0

            Gizmos.cuboid(
                AABB.ofSize(origin, size, size, size), GizmoStyle.fill(ARGB.colorFromFloat(0.35f, 1.0f, 1.0f, 0.0f))
            )
        }

        forEachListener(values) { origin, _ ->
            Gizmos.cuboid(
                AABB.ofSize(origin, 0.5, BOX_HEIGHT, 0.5).move(0.0, 0.5, 0.0),
                GizmoStyle.fill(ARGB.colorFromFloat(0.35f, 1.0f, 1.0f, 0.0f))
            )
        }

        forEachListener(values) { origin, _ ->
            Gizmos.billboardText(
                "Listener Origin", origin.add(0.0, 1.8, 0.0), Style.whiteAndCentered().withScale(0.4f)
            )

            Gizmos.billboardText(
                BlockPos.containing(origin).toString(),
                origin.add(0.0, 1.5, 0.0),
                Style.forColorAndCentered(0xFF95CDCF.toInt()).withScale(0.4f)
            )
        }
    }

    private fun interface ListenerVisitor {
        fun accept(origin: Vec3, radius: Int)
    }
}