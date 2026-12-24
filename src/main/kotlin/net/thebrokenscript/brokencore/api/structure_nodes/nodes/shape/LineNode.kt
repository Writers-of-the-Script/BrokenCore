package net.thebrokenscript.brokencore.api.structure_nodes.nodes.shape

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.Vec3
import net.thebrokenscript.brokencore.api.dsl.distanceToLineSegmentSqr
import net.thebrokenscript.brokencore.api.dsl.putVec3i
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractShapeNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes

@UnfinishedApi
class LineNode(nodePos: BlockPos) : AbstractShapeNode(nodePos) {
    override val type = BCStructureNodeTypes.LINE.key
    var xA by slot(0)
    var yA by slot(0)
    var zA by slot(0)
    var xB by slot(0)
    var yB by slot(0)
    var zB by slot(0)
    var dist by slot(0.0)
    override fun canLinkFrom(node: AbstractStructureNode) = isDistortion || isGradient

    override fun toNBT() = CompoundTag().apply {
        saveBaseVars(this)
        putVec3i("a", xA, yA, zA)
        putVec3i("b", xB, yB, zB)
        putDouble("dist", dist)
    }

    override fun inside(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ) = Vec3(pos).distanceToLineSegmentSqr(Vec3(xA, yA, zA), Vec3(xB, yB, zB)) <= dist * dist
}