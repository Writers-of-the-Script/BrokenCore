package net.thebrokenscript.brokencore.api.structure_nodes.nodes.distortion

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.putVec3i
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractDistortionNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.api.util.data.CuboidArray
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes

@UnfinishedApi
class JumbleNode(nodePos: BlockPos) : AbstractDistortionNode(nodePos) {
    override val type = BCStructureNodeTypes.JUMBLE.key
    var xRange by slot(1)
    var yRange by slot(1)
    var zRange by slot(1)
    var chance by slot(0.5)

    override fun toNBT() = CompoundTag().apply {
        putVec3i("range", xRange, yRange, zRange)
        putDouble("chance", chance)
    }

    override fun canLinkTo(node: AbstractStructureNode) = true

    override fun canLinkFrom(node: AbstractStructureNode) = node.canLinkTo(this)

    override fun distort(
        pos: BlockPos,
        posMap: CuboidArray<BlockPos>,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ) {
        val ofs = pos.offset(
            random.nextIntBetweenInclusive(-xRange, xRange),
            random.nextIntBetweenInclusive(-yRange, yRange),
            random.nextIntBetweenInclusive(-zRange, zRange),
        )
        posMap[ofs] = pos
        posMap[pos] = ofs
    }
}