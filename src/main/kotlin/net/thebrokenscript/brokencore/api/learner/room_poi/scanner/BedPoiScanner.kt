package net.thebrokenscript.brokencore.api.learner.room_poi.scanner

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BedPart
import net.thebrokenscript.brokencore.api.dsl.toVoxelShape
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object BedPoiScanner : RoomPoiScanner() {
    override fun trigger(
        blockPos: BlockPos,
        state: BlockState,
        level: Level
    ) = state.block is BedBlock

    override fun scan(
        blockPos: BlockPos,
        state: BlockState,
        level: Level,
        skipPositions: HashSet<BlockPos>
    ): RoomPoi {
        val facing = state.getValue(BedBlock.FACING)
        val isHead = state.getValue(BedBlock.PART) == BedPart.HEAD
        val otherPos = blockPos.relative(if (isHead) facing.opposite else facing)

        skipPositions.add(blockPos)
        skipPositions.add(otherPos)

        val color = (state.block as BedBlock).color.serializedName
        return RoomPoi(listOf(blockPos, otherPos).toVoxelShape(), blockPos, color)
    }

}