package net.thebrokenscript.brokencore.impl.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.tags.FluidTags
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.SimpleWaterloggedBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.level.material.Fluids
import net.minecraft.world.level.pathfinder.PathComputationType
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.impl.registry.BCStateProperties
import kotlin.math.abs

open class VerticalSlabBlock : Block, SimpleWaterloggedBlock {
    override fun codec() = CODEC

    constructor(properties: Properties) : super(properties) {
        registerDefaultState(
            defaultBlockState()
                .setValue(TYPE, VerticalSlabType.NORTH)
                .setValue(WATERLOGGED, false)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(TYPE, WATERLOGGED)
    }

    override fun useShapeForLightOcclusion(state: BlockState) = !state.getValue(TYPE).isDouble

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        val direction = state.getValue(TYPE).direction ?: return Shapes.block()
        return SHAPES.getValue(direction)
    }

    override fun rotate(state: BlockState, rotation: Rotation): BlockState {
        val direction = state.getValue(TYPE).direction ?: return state
        return state.setValue(TYPE, VerticalSlabType.from(rotation.rotate(direction)))
    }

    override fun mirror(state: BlockState, mirror: Mirror): BlockState {
        val direction = state.getValue(TYPE).direction ?: return state
        return state.setValue(TYPE, VerticalSlabType.from(mirror.mirror(direction)))
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState? {
        val pos = context.clickedPos
        val existing = context.level.getBlockState(pos)

        if (existing.`is`(this)) {
            return existing
                .setValue(TYPE, VerticalSlabType.DOUBLE)
                .setValue(WATERLOGGED, false)
        }

        val face = context.clickedFace
        val facing = if (face.axis.isHorizontal) {
            face.opposite
        } else {
            val dx = context.clickLocation.x - pos.x - 0.5
            val dz = context.clickLocation.z - pos.z - 0.5

            when {
                abs(dx) < EPSILON && abs(dz) < EPSILON -> context.horizontalDirection.opposite
                abs(dx) > abs(dz) -> if (dx > 0.0) Direction.EAST else Direction.WEST
                else -> if (dz > 0.0) Direction.SOUTH else Direction.NORTH
            }
        }

        return defaultBlockState()
            .setValue(TYPE, VerticalSlabType.from(facing))
            .setValue(WATERLOGGED, context.level.getFluidState(pos).type === Fluids.WATER)
    }

    override fun canBeReplaced(state: BlockState, useContext: BlockPlaceContext): Boolean {
        val type = state.getValue(TYPE)

        if (type.isDouble || !useContext.itemInHand.`is`(asItem())) return false
        if (!useContext.replacingClickedOnBlock()) return true

        val face = useContext.clickedFace
        return face == type.direction!!.opposite || face.axis.isVertical
    }

    override fun getFluidState(state: BlockState): FluidState =
        if (state.getValue(WATERLOGGED)) Fluids.WATER.getSource(false) else super.getFluidState(state)

    override fun placeLiquid(level: LevelAccessor, pos: BlockPos, state: BlockState, fluidState: FluidState) =
        !state.getValue(TYPE).isDouble && super.placeLiquid(level, pos, state, fluidState)

    override fun canPlaceLiquid(
        player: Player?, level: BlockGetter, pos: BlockPos, state: BlockState, fluid: Fluid
    ) = !state.getValue(TYPE).isDouble && super.canPlaceLiquid(player, level, pos, state, fluid)

    override fun updateShape(
        state: BlockState,
        facing: Direction,
        facingState: BlockState,
        level: LevelAccessor,
        currentPos: BlockPos,
        facingPos: BlockPos
    ): BlockState {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level))
        }

        return super.updateShape(state, facing, facingState, level, currentPos, facingPos)
    }

    override fun isPathfindable(state: BlockState, pathComputationType: PathComputationType) =
        when (pathComputationType) {
            PathComputationType.LAND -> false
            PathComputationType.WATER -> state.fluidState.`is`(FluidTags.WATER)
            PathComputationType.AIR -> false
        }

    companion object {
        val CODEC: MapCodec<VerticalSlabBlock> = simpleCodec(::VerticalSlabBlock)
        val TYPE: EnumProperty<VerticalSlabType> = BCStateProperties.VERTICAL_SLAB_TYPE
        val WATERLOGGED: BooleanProperty = BlockStateProperties.WATERLOGGED

        private const val EPSILON = 1.0e-5

        protected val SHAPES: Map<Direction, VoxelShape> = mapOf(
            Direction.NORTH to box(0.0, 0.0, 0.0, 16.0, 16.0, 8.0),
            Direction.SOUTH to box(0.0, 0.0, 8.0, 16.0, 16.0, 16.0),
            Direction.WEST to box(0.0, 0.0, 0.0, 8.0, 16.0, 16.0),
            Direction.EAST to box(8.0, 0.0, 0.0, 16.0, 16.0, 16.0),
        )
    }
}
