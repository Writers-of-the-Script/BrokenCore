package net.thebrokenscript.brokencore.api.structure_nodes.nodes.math

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceKey
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractMathNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.api.structure_nodes.registry.StructureNodeType
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes

@UnfinishedApi
class NumberNode(nodePos: BlockPos) : AbstractMathNode<Double>(nodePos) {
    override val type: ResourceKey<StructureNodeType<*>> = BCStructureNodeTypes.NUMBER.key
    var value by slot(0.0)
    override fun evaluate(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ) = value

    override fun canLinkFrom(node: AbstractStructureNode) = false
    override fun toNBT() = CompoundTag().apply { putDouble("val", value) }
    override fun needsGui() = true
}