package net.thebrokenscript.brokencore.api.structure_nodes.nodes.blockstate

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.NbtUtils
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractBlockStateNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes

@UnfinishedApi
class RandomBlockStateNode(nodePos: BlockPos) : AbstractBlockStateNode(nodePos) {
    var states: List<BlockState> = listOf()
    override val type = BCStructureNodeTypes.SIMPLE_STATE.key
    override fun sample(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ) = states.random()

    override fun canLinkFrom(node: AbstractStructureNode) = false

    override fun toNBT() = CompoundTag().apply {
        val list = ListTag()
        states.forEach { list.add(NbtUtils.writeBlockState(it)) }
        put("states", list)
    }
}