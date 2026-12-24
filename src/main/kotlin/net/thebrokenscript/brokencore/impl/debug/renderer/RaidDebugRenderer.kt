package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.util.ARGB

object RaidDebugRenderer : DebugRenderer(DebugOptions.RAIDS) {
    private const val MAX_RENDER_DIST = 160.0
    private const val TEXT_SCALE = 0.64f

    private fun highlightRaidCenter(raidCenter: BlockPos) {
        Gizmos.cuboid(raidCenter, GizmoStyle.fill(ARGB.colorFromFloat(0.15f, 1.0f, 0.0f, 0.0f)))
        renderTextOverBlock("Raid center", raidCenter, 0xFFFF0000.toInt())
    }

    private fun renderTextOverBlock(text: String, pos: BlockPos, color: Int) {
        Gizmos.billboardText(
            text,
            Vec3.atLowerCornerWithOffset(pos, 0.5, 1.3, 0.5),
            TextGizmo.Style.forColor(color).withScale(TEXT_SCALE)
        ).setAlwaysOnTop()
    }

    private val camera get() = minecraft.gameRenderer.mainCamera

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val playerPos = camera.blockPosition

        values.forEachChunk(DebugSubscriptions.RAIDS) { _, raidCenters ->
            for (raidCenter in raidCenters) {
                if (playerPos.closerThan(raidCenter, MAX_RENDER_DIST)) {
                    highlightRaidCenter(raidCenter)
                }
            }
        }
    }
}