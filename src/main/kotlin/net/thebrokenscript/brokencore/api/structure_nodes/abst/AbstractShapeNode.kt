package net.thebrokenscript.brokencore.api.structure_nodes.abst

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.RandomSource
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.getBlockPos
import net.thebrokenscript.brokencore.api.dsl.getBlockState
import net.thebrokenscript.brokencore.api.dsl.putBlockPos
import net.thebrokenscript.brokencore.api.dsl.putBlockState

@UnfinishedApi
abstract class AbstractShapeNode(nodePos: BlockPos) : AbstractStructureNode(nodePos) {
    final override val variant = Variant.SHAPE
    var xOffset by slot(0)
    var yOffset by slot(0)
    var zOffset by slot(0)
    var insideState: BlockState by slot(Blocks.AIR.defaultBlockState())
    var outsideState: BlockState by slot(Blocks.AIR.defaultBlockState())


    override fun canLinkTo(node: AbstractStructureNode) = needsShapeNodes()
    fun saveBaseVars(tag: CompoundTag) {
        tag.putBlockPos("ofs", BlockPos(xOffset, yOffset, zOffset))
        tag.putBlockState("inside", insideState)
        tag.putBlockState("outside", outsideState)
    }
    fun loadBaseVars(tag: CompoundTag, level: Level) {
        val ofs = tag.getBlockPos("ofs")
        xOffset = ofs.x
        yOffset = ofs.y
        zOffset = ofs.z
        insideState = tag.getBlockState("inside", level)
        outsideState = tag.getBlockState("outside", level)
    }
    abstract fun inside(pos: BlockPos, existingState: BlockState, level: LevelAccessor, random: RandomSource): Boolean
    final override fun getter(pos: BlockPos, existingState: BlockState, level: LevelAccessor, random: RandomSource) =
        inside(pos, existingState, level, random)

    override fun needsNumbers() = true
}