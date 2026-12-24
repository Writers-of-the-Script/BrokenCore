package net.thebrokenscript.brokencore.api.structure_nodes.nodes.condition

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractConditionNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes

@UnfinishedApi
class RandomChanceNode(nodePos: BlockPos) : AbstractConditionNode(nodePos) {
    override val type = BCStructureNodeTypes.RANDOM_CHANCE.key
    var chance by slot(0.0)

    override fun canLinkTo(node: AbstractStructureNode) = true
    override fun canLinkFrom(node: AbstractStructureNode) = false

    override fun toNBT() = CompoundTag().apply { putDouble("chance", chance) }

    override fun check(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ) = random.nextDouble() < chance
}