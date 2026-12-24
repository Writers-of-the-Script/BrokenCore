package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.api.structure_nodes.registry.StructureNodeType

@UnfinishedApi
class StructureNodeTypeBuilder<T: AbstractStructureNode>(
    parent: BrokenReg,
    name: String,
    private val ctor: (nodePos: BlockPos, data: CompoundTag, level: Level) -> T
) : SimpleBuilder<StructureNodeTypeBuilder<*>, StructureNodeType<*>>(parent, BCRegistries.STRUCTURE_NODE_TYPE_KEY, name) {
    override fun createObject() = StructureNodeType(ctor)
}