package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos

object SolidFaceRenderer : DebugRenderer(DebugOptions.SOLID_FACES) {
    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val level = minecraft.player!!.level()
        val playerPos = BlockPos.containing(camX, camY, camZ)

        for (blockPos in BlockPos.betweenClosed(playerPos.offset(-6, -6, -6), playerPos.offset(6, 6, 6))) {
            val blockState = level.getBlockState(blockPos)

            if (!blockState.`is`(Blocks.AIR)) {
                val shape = blockState.getShape(level, blockPos)

                for (outlineBox in shape.toAabbs()) {
                    val aabb = outlineBox.move(blockPos).inflate(0.002)
                    val color = 0x80FF0000.toInt()
                    val min = aabb.minPosition
                    val max = aabb.maxPosition

                    addFaceIfSturdy(blockPos, blockState, level, Direction.WEST, min, max, color)
                    addFaceIfSturdy(blockPos, blockState, level, Direction.SOUTH, min, max, color)
                    addFaceIfSturdy(blockPos, blockState, level, Direction.EAST, min, max, color)
                    addFaceIfSturdy(blockPos, blockState, level, Direction.NORTH, min, max, color)
                    addFaceIfSturdy(blockPos, blockState, level, Direction.DOWN, min, max, color)
                    addFaceIfSturdy(blockPos, blockState, level, Direction.UP, min, max, color)
                }
            }
        }
    }

    private fun addFaceIfSturdy(
        blockPos: BlockPos,
        blockState: BlockState,
        level: BlockGetter,
        direction: Direction,
        cornerA: Vec3,
        cornerB: Vec3,
        color: Int
    ) {
        if (blockState.isFaceSturdy(level, blockPos, direction)) {
            Gizmos.rect(cornerA, cornerB, direction, GizmoStyle.fill(color))
        }
    }
}