package net.thebrokenscript.brokencore.api.registry.objects

import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState

/**
 * An extension of the [RegistryEntry] class for [BlockEntity] objects, adding various convenience methods.
 */
class BlockEntityEntry<T : BlockEntity>(key: ResourceKey<BlockEntityType<*>>) :
    RegistryEntry<BlockEntityType<*>, BlockEntityType<T>>(key) {
    fun create(pos: BlockPos, state: BlockState): T = get().create(pos, state)!!
}