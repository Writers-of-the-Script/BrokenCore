package net.thebrokenscript.brokencore.api.structure_nodes.nodes.blockstate

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.putBlockState
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractBlockStateNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes

@UnfinishedApi
class SimpleBlockStateNode(nodePos: BlockPos) : AbstractBlockStateNode(nodePos) {
    var state: BlockState by slot(Blocks.AIR.defaultBlockState())
    override val type = BCStructureNodeTypes.SIMPLE_STATE.key
    override fun sample(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ): BlockState = state
    override fun canLinkFrom(node: AbstractStructureNode) = false
    override fun toNBT() = CompoundTag().apply { putBlockState("state", state) }
}