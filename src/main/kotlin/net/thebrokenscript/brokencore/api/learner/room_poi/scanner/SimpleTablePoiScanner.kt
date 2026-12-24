package net.thebrokenscript.brokencore.api.learner.room_poi.scanner

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.CarpetBlock
import net.minecraft.world.level.block.FenceBlock
import net.minecraft.world.level.block.PressurePlateBlock
import net.minecraft.world.level.block.WallBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.shapes.Shapes
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object SimpleTablePoiScanner : RoomPoiScanner() {
    override fun trigger(
        blockPos: BlockPos,
        state: BlockState,
        level: Level
    ): Boolean {
        return if (isPost(state))
            isTableTop(level.getBlockState(blockPos.offset(0,1,0)))
        else if (isTableTop(state))
            isPost(level.getBlockState(blockPos.offset(0,1,0)))
        else false
    }
    fun isPost(state: BlockState): Boolean {
        return state.block is FenceBlock || state.block is WallBlock
    }
    fun isTableTop(state: BlockState): Boolean {
        return when(state.block) {
            is CarpetBlock, is PressurePlateBlock -> true
            else -> false
        }
    }
    override fun scan(
        blockPos: BlockPos,
        state: BlockState,
        level: Level,
        skipPositions: HashSet<BlockPos>
    ): RoomPoi {
        val minY = if (isTableTop(state)) -1 else 0
        val maxY = if (isPost(state)) 2 else 0
        val aabb = AABB(
            blockPos.x.toDouble(),
            blockPos.y.toDouble() + minY,
            blockPos.z.toDouble(),
            blockPos.x + 1.0,
            blockPos.y.toDouble() + maxY,
            blockPos.z + 1.0
        )
        val shape = Shapes.create(
            blockPos.x.toDouble(),
            blockPos.y.toDouble() + minY,
            blockPos.z.toDouble(),
            blockPos.x + 1.0,
            blockPos.y.toDouble() + maxY,
            blockPos.z + 1.0
        )
        skipPositions.add(BlockPos(
            blockPos.x,
            blockPos.y + minY,
            blockPos.z
        ))
        skipPositions.add(BlockPos(
            blockPos.x,
            blockPos.y + maxY,
            blockPos.z
        ))
        return RoomPoi(shape, blockPos.offset(0, minY, 0), "table")
    }
}