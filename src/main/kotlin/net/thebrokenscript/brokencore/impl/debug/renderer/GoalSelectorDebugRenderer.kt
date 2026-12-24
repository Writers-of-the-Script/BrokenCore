package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions

object GoalSelectorDebugRenderer : DebugRenderer(DebugOptions.GOAL_SELECTORS) {
    private const val MAX_RENDER_DIST = 160.0

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val camera = minecraft.gameRenderer.mainCamera
        val playerPos = BlockPos.containing(camera.position.x, 0.0, camera.position.z)

        values.forEachEntity(DebugSubscriptions.GOAL_SELECTORS) { entity, goalInfo ->
            if (playerPos.closerThan(entity.blockPosition(), MAX_RENDER_DIST)) {
                for (i in goalInfo.goals.indices) {
                    val goal = goalInfo.goals[i]
                    val x = entity.blockX + 0.5
                    val y = entity.y + 2.0 + i * 0.25
                    val z = entity.blockZ + 0.5
                    val color = if (goal.isRunning) 0xFF00FF00.toInt() else 0xFFCCCCCC.toInt()

                    Gizmos.billboardText(goal.name, Vec3(x, y, z), TextGizmo.Style.forColorAndCentered(color))
                }
            }
        }
    }
}