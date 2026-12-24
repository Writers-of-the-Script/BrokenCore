package net.thebrokenscript.brokencore.api.structure_nodes.abst

import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi

@UnfinishedApi
abstract class AbstractMathNode<T: Any>(nodePos: BlockPos) : AbstractStructureNode(nodePos) {
    override val variant = Variant.MATH

    abstract fun evaluate(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ): T
    final override fun getter(pos: BlockPos, existingState: BlockState, level: LevelAccessor, random: RandomSource) =
        evaluate(pos, existingState, level, random)
    open fun constable() = false
    override fun canLinkTo(node: AbstractStructureNode) = node.needsNumbers()
    override fun canLinkFrom(node: AbstractStructureNode) = node.isGradient || node.isMath
}