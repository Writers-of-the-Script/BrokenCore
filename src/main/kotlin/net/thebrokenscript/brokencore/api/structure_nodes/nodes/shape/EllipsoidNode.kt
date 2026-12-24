package net.thebrokenscript.brokencore.api.structure_nodes.nodes.shape

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.putVec3
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractShapeNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes
import kotlin.math.pow

@UnfinishedApi
class EllipsoidNode(nodePos: BlockPos) : AbstractShapeNode(nodePos) {
    override val type = BCStructureNodeTypes.ELLIPSOID.key
    var xScale by slot(1.0)
    var yScale by slot(1.0)
    var zScale by slot(1.0)

    override fun canLinkFrom(node: AbstractStructureNode) = isDistortion || isGradient

    override fun toNBT() = CompoundTag().apply {
        saveBaseVars(this)
        putVec3("scale", xScale, yScale, zScale)
    }

    override fun inside(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ): Boolean {
        val rX = xScale
        val rY = yScale
        val rZ = zScale
        val cX = (xOffset + nodePos.x + pos.x).toDouble()
        val cY = (yOffset + nodePos.y + pos.y).toDouble()
        val cZ = (zOffset + nodePos.z + pos.z).toDouble()
        val termX = (pos.x - cX).pow(2.0) / (rX * rX)
        val termY = (pos.y - cY).pow(2.0) / (rY * rY)
        val termZ = (pos.z - cZ).pow(2.0) / (rZ * rZ)
        return termX + termY + termZ < 1.0
    }
}