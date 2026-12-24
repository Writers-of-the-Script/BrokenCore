package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.tags.FluidTags
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo
import net.thebrokenscript.brokencore.impl.debug.util.ARGB

object WaterDebugRenderer : DebugRenderer(DebugOptions.WATER) {
    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val pos = minecraft.player!!.blockPosition()
        val level = minecraft.player!!.level()

        for (blockPos in BlockPos.betweenClosed(pos.offset(-10, -10, -10), pos.offset(10, 10, 10))) {
            val state = level.getFluidState(blockPos)

            if (state.`is`(FluidTags.WATER)) {
                val height = (blockPos.y + state.getHeight(level, blockPos)).toDouble()

                Gizmos.cuboid(
                    AABB(
                        (blockPos.x + 0.01f).toDouble(),
                        (blockPos.y + 0.01f).toDouble(),
                        (blockPos.z + 0.01f).toDouble(),
                        (blockPos.x + 0.99f).toDouble(),
                        height,
                        (blockPos.z + 0.99f).toDouble()
                    ), GizmoStyle.fill(ARGB.colorFromFloat(0.15f, 0.0f, 1.0f, 0.0f))
                )
            }
        }

        for (blockPos in BlockPos.betweenClosed(pos.offset(-10, -10, -10), pos.offset(10, 10, 10))) {
            val state = level.getFluidState(blockPos)

            if (state.`is`(FluidTags.WATER)) {
                Gizmos.billboardText(
                    state.amount.toString(),
                    Vec3.atLowerCornerWithOffset(blockPos, 0.5, state.getHeight(level, blockPos).toDouble(), 0.5),
                    TextGizmo.Style.forColorAndCentered(0xFF000000.toInt())
                )
            }
        }
    }
}