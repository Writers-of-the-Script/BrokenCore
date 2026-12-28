package net.thebrokenscript.brokencore.api.structure_nodes.abst

import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.util.data.CuboidArray

@UnfinishedApi
abstract class AbstractDistortionNode(nodePos: BlockPos) : AbstractStructureNode(nodePos) {
    final override val variant = Variant.DISTORTION
    abstract fun distort(pos: BlockPos, posMap: CuboidArray<BlockPos>, existingState: BlockState, level: LevelAccessor, random: RandomSource)
    override fun needsNumbers() = true

    final override fun getter(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ): Any = throw RuntimeException("Getters may not be called on distortion nodes")
}