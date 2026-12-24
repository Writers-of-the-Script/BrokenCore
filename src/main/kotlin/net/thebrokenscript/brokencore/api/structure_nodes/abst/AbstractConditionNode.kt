package net.thebrokenscript.brokencore.api.structure_nodes.abst

import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi

@UnfinishedApi
abstract class AbstractConditionNode(nodePos: BlockPos) : AbstractStructureNode(nodePos) {
    final override val variant = Variant.CONDITION
    abstract fun check(pos: BlockPos, existingState: BlockState, level: LevelAccessor, random: RandomSource): Boolean

    final override fun getter(pos: BlockPos, existingState: BlockState, level: LevelAccessor, random: RandomSource) =
        check(pos, existingState, level, random)
}