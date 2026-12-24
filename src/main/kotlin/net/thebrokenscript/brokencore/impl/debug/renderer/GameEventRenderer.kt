package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo.Style
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.util.ARGB

object GameEventRenderer : DebugRenderer(DebugOptions.GAME_EVENTS) {
    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        values.forEachEvent(DebugSubscriptions.GAME_EVENTS) { event, _, _ ->
            val origin = event.pos
            val size = 0.4
            val box = AABB.ofSize(origin.add(0.0, 0.5, 0.0), size, 0.9, size)

            Gizmos.cuboid(box, GizmoStyle.fill(ARGB.colorFromFloat(0.2f, 1.0f, 1.0f, 1.0f)))

            Gizmos.billboardText(
                event.event.registeredName,
                origin.add(0.0, 0.85, 0.0),
                Style.forColorAndCentered(0xFF8C9191.toInt()).withScale(0.12f)
            )
        }
    }
}