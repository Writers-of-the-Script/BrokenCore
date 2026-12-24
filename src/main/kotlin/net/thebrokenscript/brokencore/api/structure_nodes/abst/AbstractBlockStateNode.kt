package net.thebrokenscript.brokencore.api.structure_nodes.abst

import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi

@UnfinishedApi
abstract class AbstractBlockStateNode(nodePos: BlockPos) : AbstractStructureNode(nodePos) {
    final override val variant = Variant.BLOCKSTATE
    abstract fun sample(pos: BlockPos, existingState: BlockState, level: LevelAccessor, random: RandomSource): BlockState
    override fun canLinkTo(node: AbstractStructureNode) = node.needsBlockStateNodes()
    final override fun getter(pos: BlockPos, existingState: BlockState, level: LevelAccessor, random: RandomSource) =
        sample(pos, existingState, level, random)
}