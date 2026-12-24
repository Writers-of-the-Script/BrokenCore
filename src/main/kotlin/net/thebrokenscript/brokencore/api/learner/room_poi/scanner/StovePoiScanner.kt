package net.thebrokenscript.brokencore.api.learner.room_poi.scanner

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseRailBlock
import net.minecraft.world.level.block.CampfireBlock
import net.minecraft.world.level.block.TrapDoorBlock
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.dsl.toVoxelShape
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object StovePoiScanner : RoomPoiScanner() {
    override fun trigger(
        blockPos: BlockPos,
        state: BlockState,
        level: Level
    ): Boolean {
        return if (isTrapdoor(state))
            isCampfire(level.getBlockState(blockPos.offset(0, -3, 0))) &&
                isRail(level.getBlockState(blockPos.offset(0, -1, 0)))
        else if (isCampfire(state))
            isTrapdoor(level.getBlockState(blockPos.offset(0, 3, 0))) &&
                isRail(level.getBlockState(blockPos.offset(0, -1, 0)))
        else if (isRail(state)) {
            isTrapdoor(level.getBlockState(blockPos.offset(0, 1, 0))) &&
                isCampfire(level.getBlockState(blockPos.offset(0, -2, 0)))
        } else false
    }

    fun isTrapdoor(state: BlockState) = state.block is TrapDoorBlock
    fun isRail(state: BlockState) = state.block is BaseRailBlock
    fun isCampfire(state: BlockState) = state.block is CampfireBlock
    override fun scan(
        blockPos: BlockPos,
        state: BlockState,
        level: Level,
        skipPositions: HashSet<BlockPos>
    ): RoomPoi {
        val railPosOfs = if (isCampfire(state)) 2 else if (isTrapdoor(state)) -1 else 0
        val campfirePosOfs = if (isRail(state)) -2 else if (isTrapdoor(state)) -3 else 0
        val trapdoorPosOfs = if (isCampfire(state)) 3 else if (isRail(state)) 1 else 0
        val railPos = blockPos.offset(0, railPosOfs, 0)
        val campfirePos = blockPos.offset(0, campfirePosOfs, 0)
        val trapdoorPos = blockPos.offset(0, trapdoorPosOfs, 0)
        return RoomPoi(listOf(railPos, campfirePos, trapdoorPos).toVoxelShape(), blockPos, "stove")
    }
}