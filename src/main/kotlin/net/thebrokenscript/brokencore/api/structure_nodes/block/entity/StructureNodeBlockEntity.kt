package net.thebrokenscript.brokencore.api.structure_nodes.block.entity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.dsl.rayTester
import net.thebrokenscript.brokencore.api.structure_nodes.RootStructureNode
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.api.util.data.VarContainer

@UnfinishedApi
class StructureNodeBlockEntity(type: BlockEntityType<*>, pos: BlockPos, blockState: BlockState) : BlockEntity(type, pos, blockState) {
    lateinit var node: RootStructureNode private set
    var renderingPreview = false
    var renderingDisplay = false



    override fun saveAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.saveAdditional(tag, registries)
        val error = VarContainer<String?>(null)
        node.traverseSave(error)?.run { tag.put("node", this) } ?: throw RuntimeException(error.v)
    }

    override fun loadAdditional(tag: CompoundTag, registries: HolderLookup.Provider) {
        super.loadAdditional(tag, registries)
        node = AbstractStructureNode.load(tag.getCompound("node"), blockPos, level!!)
    }

    fun getHovered(player: Player): AbstractStructureNode? {
        val intersection = player.rayTester
        var current: AbstractStructureNode? = null
        var lastDist = Double.POSITIVE_INFINITY
        node.traverse {
            val dist = current?.nodelet?.position?.distanceToSqr(it.nodelet.position) ?: lastDist
            val shouldUpdate = current == null || dist < lastDist
            if (shouldUpdate && it.nodelet.testRay(intersection)) {
                current = it
                lastDist = dist
            }
        }
        return current
    }

}