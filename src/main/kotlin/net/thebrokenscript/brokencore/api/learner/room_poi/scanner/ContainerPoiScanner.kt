package net.thebrokenscript.brokencore.api.learner.room_poi.scanner

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BarrelBlock
import net.minecraft.world.level.block.ChestBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.ChestType
import net.thebrokenscript.brokencore.api.dsl.offset
import net.thebrokenscript.brokencore.api.dsl.toVoxelShape
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

@ForceRuntimeInit
object ContainerPoiScanner : RoomPoiScanner() {
    override fun trigger(
        blockPos: BlockPos,
        state: BlockState,
        level: Level
    ): Boolean {
        return when (state.block) {
            is ChestBlock, is BarrelBlock -> true
            else -> false
        }
    }

    override fun scan(
        blockPos: BlockPos,
        state: BlockState,
        level: Level,
        skipPositions: HashSet<BlockPos>
    ): RoomPoi {
        val positions = getContainerPositions(blockPos, state)
        skipPositions.addAll(positions.second)
        return RoomPoi(positions.second.toVoxelShape(), blockPos, positions.first)
    }

    private fun getContainerPositions(
        blockPos: BlockPos,
        state: BlockState
    ): Pair<String, List<BlockPos>> {
        val positions = mutableListOf(blockPos)
        if (state.block is BarrelBlock) return "barrel" to positions
        val chestType = state.getValue(ChestBlock.TYPE)
        if (chestType == ChestType.SINGLE) return "chest" to positions
        val dir = when (state.getValue(ChestBlock.FACING)) {
            Direction.NORTH -> Direction.EAST
            Direction.SOUTH -> Direction.WEST
            Direction.EAST -> Direction.SOUTH
            else -> Direction.NORTH // west
        }
        val left = chestType == ChestType.LEFT
        positions.add(blockPos.offset(if (left) dir else dir.opposite))
        return "double_chest" to positions
    }

}