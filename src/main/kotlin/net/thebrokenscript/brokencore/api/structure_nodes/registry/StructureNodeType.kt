package net.thebrokenscript.brokencore.api.structure_nodes.registry

import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode

@UnfinishedApi
class StructureNodeType<T: AbstractStructureNode> internal constructor(
    internal val ctor: (nodePos: BlockPos, data: CompoundTag, level: Level) -> T
)