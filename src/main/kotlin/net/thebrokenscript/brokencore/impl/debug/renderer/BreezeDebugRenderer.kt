package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.util.ARGB
import java.util.*

object BreezeDebugRenderer : DebugRenderer(DebugOptions.BREEZE_MOB) {
    private val JUMP_TARGET_LINE_COLOR = ARGB.color(255, 255, 100, 255)
    private val TARGET_LINE_COLOR = ARGB.color(255, 100, 255, 255)
    private val INNER_CIRCLE_COLOR = ARGB.color(255, 0, 255, 0)
    private val MIDDLE_CIRCLE_COLOR = ARGB.color(255, 255, 165, 0)
    private val OUTER_CIRCLE_COLOR = ARGB.color(255, 255, 0, 0)

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val level = minecraft.level

        values.forEachEntity(DebugSubscriptions.BREEZES) { entity, info ->
            info.attackTarget
                .flatMap { Optional.ofNullable(level!!.getEntity(it)) }
                .map { it.getPosition(minecraft.timer.getGameTimeDeltaPartialTick(true)) }
                .ifPresent {
                    Gizmos.arrow(entity.position(), it, TARGET_LINE_COLOR)

                    val drawCenter = it.add(0.0, 0.01, 0.0)

                    Gizmos.circle(drawCenter, 4.0f, GizmoStyle.stroke(INNER_CIRCLE_COLOR))
                    Gizmos.circle(drawCenter, 8.0f, GizmoStyle.stroke(MIDDLE_CIRCLE_COLOR))
                    Gizmos.circle(drawCenter, 24.0f, GizmoStyle.stroke(OUTER_CIRCLE_COLOR))
                }

            info.jumpTarget.ifPresent {
                Gizmos.arrow(entity.position(), Vec3.atCenterOf(it), JUMP_TARGET_LINE_COLOR)

                Gizmos.cuboid(
                    AABB.unitCubeFromLowerCorner(Vec3.atLowerCornerOf(it)),
                    GizmoStyle.fill(ARGB.colorFromFloat(1.0f, 1.0f, 0.0f, 0.0f))
                )
            }
        }
    }
}