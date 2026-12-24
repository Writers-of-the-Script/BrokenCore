package net.thebrokenscript.brokencore.api.fluids

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.material.FlowingFluid
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.FluidState
import net.thebrokenscript.brokencore.impl.BrokenCoreInternal
import java.util.*
import java.util.function.Supplier

abstract class BaseFlowingFluid protected constructor(properties: Properties) : FlowingFluid() {
    private val fluidInfoSupplier: Supplier<out FluidInfo> = properties.fluidInfo
    private val flowing: Supplier<out Fluid> = properties.flowing
    private val still: Supplier<out Fluid> = properties.still
    private val bucket: Supplier<out Item>? = properties.bucket
    private val block: Supplier<out LiquidBlock>? = properties.block
    private val slopeFindDistance: Int = properties.slopeFindDistance
    private val levelDecreasePerBlock: Int = properties.levelDecreasePerBlock
    private val explosionResistance: Float = properties.explosionResistance
    private val tickRate: Int = properties.tickRate

    val fluidInfo get() = fluidInfoSupplier.get()

    override fun getFlowing() = flowing.get()
    override fun getSource() = still.get()
    override fun canConvertToSource(level: Level) = false

    open fun canConvertToSource(state: FluidState, level: Level, pos: BlockPos): Boolean =
        fluidInfo.canConvertToSource(state, level, pos)

    override fun beforeDestroyingBlock(worldIn: LevelAccessor, pos: BlockPos, state: BlockState) {
        val blockEntity = if (state.hasBlockEntity()) worldIn.getBlockEntity(pos) else null

        Block.dropResources(state, worldIn, pos, blockEntity)
    }

    override fun getSlopeFindDistance(worldIn: LevelReader) = slopeFindDistance
    override fun getDropOff(worldIn: LevelReader) = levelDecreasePerBlock
    override fun getBucket(): Item = bucket?.get() ?: Items.AIR

    override fun canBeReplacedWith(
        state: FluidState, level: BlockGetter, pos: BlockPos, fluidIn: Fluid, direction: Direction
    ) = direction == Direction.DOWN && !isSame(fluidIn)

    override fun getTickDelay(level: LevelReader) = tickRate
    override fun getExplosionResistance() = explosionResistance

    override fun createLegacyBlock(state: FluidState): BlockState = block?.get()?.defaultBlockState()?.setValue(
        LiquidBlock.LEVEL, getLegacyLevel(state)
    ) ?: Blocks.AIR.defaultBlockState()

    override fun isSame(fluidIn: Fluid) = fluidIn === still.get() || fluidIn === flowing.get()

    override fun getPickupSound(): Optional<SoundEvent> = Optional.ofNullable(
        fluidInfo.getSound(FluidSoundAction.BUCKET_FILL)
    )

    class Flowing(properties: Properties) : BaseFlowingFluid(properties) {
        init {
            registerDefaultState(
                (getStateDefinition().any() as FluidState).setValue(
                    LEVEL, 7
                ) as FluidState
            )
        }

        override fun createFluidStateDefinition(builder: StateDefinition.Builder<Fluid?, FluidState?>) {
            super.createFluidStateDefinition(builder)

            builder.add(LEVEL)
        }

        override fun getAmount(state: FluidState) = state.getValue(LEVEL) as Int
        override fun isSource(state: FluidState) = false
    }

    class Source(properties: Properties) : BaseFlowingFluid(properties) {
        override fun getAmount(state: FluidState) = 8
        override fun isSource(state: FluidState) = true
    }

    @BrokenCoreInternal
    class Properties(
        @get:JvmName("getFluidInfo")
        val fluidInfo: Supplier<out FluidInfo>,
        val still: Supplier<out Fluid>,
        val flowing: Supplier<out Fluid>
    ) {
        var bucket: Supplier<out Item>? = null
        var block: Supplier<out LiquidBlock>? = null
        var slopeFindDistance: Int = 4
        var levelDecreasePerBlock: Int = 1
        var explosionResistance: Float = 1.0f
        var tickRate: Int = 5
    }
}