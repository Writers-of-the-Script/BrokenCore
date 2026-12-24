package net.thebrokenscript.brokencore.api.structure_nodes.nodes.math

import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceKey
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.putVec3i
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractMathNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.api.structure_nodes.registry.StructureNodeType
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes
import kotlin.math.sqrt

@UnfinishedApi
class DistanceNode(nodePos: BlockPos) : AbstractMathNode<Double>(nodePos) {
    override val type: ResourceKey<StructureNodeType<*>> = BCStructureNodeTypes.DISTANCE.key
    var a by slot(Vec3i.ZERO)
    var b by slot(Vec3i.ZERO)
    private val slotA = slots["a"]!!
    private val slotB = slots["b"]!!

    override fun evaluate(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ) = sqrt((slotA.evaluate(pos, existingState, level, random) as Vec3i).distSqr(
        slotB.evaluate(pos, existingState, level, random) as Vec3i))

    override fun canLinkFrom(node: AbstractStructureNode) = false
    override fun toNBT() = CompoundTag().apply {
        putVec3i("a", a)
        putVec3i("b", b)
    }
    override fun needsGui() = true
}