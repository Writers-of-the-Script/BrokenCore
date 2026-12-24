package net.thebrokenscript.brokencore.api.blocks

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.FlowingFluid

interface FluidControls {
    fun canFlow(
        level: BlockGetter,
        fluid: FlowingFluid,
        direction: Direction,
        targetPos: BlockPos,
        targetState: BlockState
    ): Boolean
}