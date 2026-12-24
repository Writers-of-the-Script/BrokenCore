package net.thebrokenscript.brokencore.api.learner.room_poi.scanner

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.StairBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Half
import net.minecraft.world.level.block.state.properties.StairsShape
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.shapes.Shapes
import net.thebrokenscript.brokencore.api.learner.room_poi.RoomPoi
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit

// Advanced couch detection algorithm
@ForceRuntimeInit
object CouchPoiScanner : RoomPoiScanner() {
    override fun trigger(
        blockPos: BlockPos,
        state: BlockState,
        level: Level
    ) = state.block is StairBlock &&
        state.getValue(StairBlock.HALF) == Half.BOTTOM &&
        isNotStaircase(state, blockPos, level)

    override fun scan(
        blockPos: BlockPos,
        state: BlockState,
        level: Level,
        skipPositions: HashSet<BlockPos>

    ): RoomPoi {
        val visited = hashSetOf<BlockPos>()
        var pos = blockPos
        var curState = level.getBlockState(pos)
        while (!visited.contains(pos) && curState.block is StairBlock) {
            visited.add(pos)
            pos = getStairOffsetPos(false, curState, pos)
            curState = level.getBlockState(pos)
        }
        var first = true

        while (!visited.contains(pos) && curState.block is StairBlock) {
            if (first) { // Now you may be wondering "shadow, why don't you put these just above this while loop?"
                pos = getStairOffsetPos(true, curState, pos) // <───────────┤
                curState = level.getBlockState(pos) // <────────────────────┘
                // Well for some reason when you do the scanning process hangs in the strangest way ive ever seen anything "hang".
                // It just stops execution at that point... It doesn't crash! It just refuses to execute code past that point.
                // Iteration? Yeah, it just exits there, values aren't reset, errors aren't thrown, it just decides to stop.
                // And yes it was a headache to work around and I still don't know why it happened at all.
                first = false
            }
            visited.add(pos)
            pos = getStairOffsetPos(true, curState, pos)
            curState = level.getBlockState(pos)
        }
        var finalShape = Shapes.empty()
        for (pos in visited) {
            finalShape = Shapes.or(Shapes.create(AABB(pos)), finalShape)
        }

        skipPositions.addAll(visited)
        return RoomPoi(finalShape, pos, if (visited.size == 1) "chair" else "couch")
    }

    fun isNotStaircase(state: BlockState, pos: BlockPos, level: Level): Boolean {
        // kinda strict but there isn't really a better way afaik
        val stateDir = state.getValue(StairBlock.FACING)
        val pos = pos.offset(stateDir.normal)
        return !level.getBlockState(pos).isCollisionShapeFullBlock(level, pos) &&
            level.getBlockState(pos.offset(0,1,0)).block !is StairBlock
    }

    fun getStairOffsetPos(left: Boolean, state: BlockState, pos: BlockPos): BlockPos {
        val stateDir = state.getValue(StairBlock.FACING)
        val shape = state.getValue(StairBlock.SHAPE)
        val dir = when(stateDir) {
            Direction.NORTH -> Direction.WEST
            Direction.SOUTH -> Direction.EAST
            Direction.EAST -> Direction.SOUTH
            else -> Direction.NORTH // west
        }
        val offsetPos = when(shape) {
            StairsShape.OUTER_LEFT, StairsShape.OUTER_RIGHT -> pos.offset(stateDir.normal)
            StairsShape.INNER_LEFT, StairsShape.INNER_RIGHT -> pos.offset(stateDir.opposite.normal)
            StairsShape.STRAIGHT -> pos
        }
        val orthoDir = if (left) dir else dir.opposite
        val ofs = offsetPos.offset(orthoDir.normal)
        return ofs
    }
}