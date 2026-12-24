package net.thebrokenscript.brokencore.api.structure_nodes.abst

import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi

@UnfinishedApi
abstract class AbstractGradientNode(nodePos: BlockPos) : AbstractStructureNode(nodePos) {
    override val variant = Variant.GRADIANT
    var minVal by slot(0.0)
    var maxVal by slot(1.0)
    val range get() = maxVal - minVal

    abstract fun sample(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ): Double

    final override fun getter(pos: BlockPos, existingState: BlockState, level: LevelAccessor, random: RandomSource) =
        sample(pos, existingState, level, random)

    override fun canLinkTo(node: AbstractStructureNode) = node.needsGradientNodes() || node.isGradient
    override fun needsNumbers() = true
}