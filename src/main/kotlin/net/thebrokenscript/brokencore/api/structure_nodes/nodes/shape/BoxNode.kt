package net.thebrokenscript.brokencore.api.structure_nodes.nodes.shape

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.contains
import net.thebrokenscript.brokencore.api.dsl.putVec3i
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractShapeNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes

@UnfinishedApi
class BoxNode(nodePos: BlockPos) : AbstractShapeNode(nodePos) {
    override val type = BCStructureNodeTypes.BOX.key
    var xSize by slot(1)
    var ySize by slot(1)
    var zSize by slot(1)

    override fun canLinkFrom(node: AbstractStructureNode) = isDistortion || isGradient

    override fun toNBT() = CompoundTag().apply {
        saveBaseVars(this)
        putVec3i("size", xSize, ySize, zSize)
    }

    override fun inside(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ): Boolean {
        val rX = xSize.toDouble()
        val rY = ySize.toDouble()
        val rZ = zSize.toDouble()
        return AABB(0.0,0.0,0.0,rX,rY,rZ).move(pos).move(nodePos).move(
            xOffset.toDouble(),
            yOffset.toDouble(),
            zOffset.toDouble()
        ).contains(pos)
    }
}