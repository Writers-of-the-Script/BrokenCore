package net.thebrokenscript.brokencore.api.structure_nodes.nodes.math

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceKey
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractMathNode
import net.thebrokenscript.brokencore.api.structure_nodes.registry.StructureNodeType
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes
import kotlin.math.tan

@UnfinishedApi
class TangentNode(nodePos: BlockPos) : AbstractMathNode<Double>(nodePos) {
    override val type: ResourceKey<StructureNodeType<*>> = BCStructureNodeTypes.TANGENT.key
    var x by slot(0.0)
    override fun toNBT() = CompoundTag().apply {
        putDouble("x", x)
    }
    private val slotX = slots["a"]!!

    override fun evaluate(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ) = tan((slotX.evaluate(pos, existingState, level, random) as Number).toDouble())

}