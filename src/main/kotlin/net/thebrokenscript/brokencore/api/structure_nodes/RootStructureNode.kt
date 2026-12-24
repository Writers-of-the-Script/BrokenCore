package net.thebrokenscript.brokencore.api.structure_nodes

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.util.RandomSource
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.impl.registry.BCStructureNodeTypes

@UnfinishedApi
class RootStructureNode(nodePos: BlockPos) : AbstractStructureNode(nodePos) {
    override val type = BCStructureNodeTypes.ROOT.key
    private val states = hashMapOf<BlockPos, BlockState>()

    override val variant = Variant.ROOT


    fun populateStates(pos: BlockPos, existingState: BlockState, level: LevelAccessor, random: RandomSource) {
        states.putAll(generate(pos, existingState, level, random))
    }
    fun generate(pos: BlockPos, existingState: BlockState, level: LevelAccessor, random: RandomSource) : HashMap<BlockPos, BlockState> {
        TODO()
    }

    fun renderPreview(origin: BlockPos, existingState: BlockState, poseStack: PoseStack, buffer: MultiBufferSource, level: ClientLevel, random: RandomSource) {
        if (states.isEmpty()) populateStates(origin, existingState, level, random)
        states.forEach { (pos, state) ->
            MC.blockRenderer.renderBatched(state, pos, level, poseStack, buffer.getBuffer(RenderType.cutout()), false, random)
        }
    }

    override fun canLinkTo(node: AbstractStructureNode) = false

    override fun canLinkFrom(node: AbstractStructureNode): Boolean {
        TODO("Not yet implemented")
    }

    override fun getter(
        pos: BlockPos,
        existingState: BlockState,
        level: LevelAccessor,
        random: RandomSource
    ): Any {
        TODO("Not yet implemented")
    }

    override fun toNBT(): CompoundTag {
        TODO("Not yet implemented")
    }

}