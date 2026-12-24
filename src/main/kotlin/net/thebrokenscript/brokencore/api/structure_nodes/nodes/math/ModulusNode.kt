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

@UnfinishedApi
class ModulusNode(nodePos: BlockPos) : AbstractMathNode<Double>(nodePos) {
    override val type: ResourceKey<StructureNodeType<*>> = BCStructureNodeTypes.MODULUS.key
    override fun toNBT() = CompoundTag().apply {
        putDouble("a", a)
        putDouble("b", b)
    }
    var a by slot(0.0)
    var b by slot(0.0)
    private val slotA = slots["a"]!!
    private val slotB = slots["b"]!!
    override fun evaluate(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ) =
        (slotA.evaluate(pos, existingState, level, random) as Number).toDouble() %
        (slotB.evaluate(pos, existingState, level, random) as Number).toDouble()

}