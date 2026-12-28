package net.thebrokenscript.brokencore.api.structure_nodes.nodes.distortion

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.nextDouble
import net.thebrokenscript.brokencore.api.dsl.putVec3
import net.thebrokenscript.brokencore.api.dsl.voxelStep
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractDistortionNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.api.util.data.CuboidArray
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes
import org.joml.Vector3d

@UnfinishedApi
class SmearNode(nodePos: BlockPos) : AbstractDistortionNode(nodePos) {
    override val type = BCStructureNodeTypes.SMEAR.key
    var xR by slot(0.0)
    var yR by slot(0.0)
    var zR by slot(0.0)
    var mi by slot(0.0)
    var mx by slot(1.0)
    var chance by slot(0.5)

    override fun toNBT() = CompoundTag().apply {
        putVec3("angle", xR, yR, zR)
        putDouble("min", mi)
        putDouble("max", mx)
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
        if (random.nextDouble() < chance) {
            val vec = Vector3d(xR, yR, zR)
            val dist = random.nextDouble(mi, mx)
            pos.voxelStep(vec, dist) {
                posMap[it] = pos
            }
        }
    }
}