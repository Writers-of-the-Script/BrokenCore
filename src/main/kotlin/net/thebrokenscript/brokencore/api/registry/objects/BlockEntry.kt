package net.thebrokenscript.brokencore.api.registry.objects

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import kotlin.jvm.optionals.getOrNull

/**
 * An extension of the [RegistryEntry] class for [Block] objects, adding various convenience methods.
 */
open class BlockEntry<T : Block>(
    key: ResourceKey<Block>, private val itemKey: ResourceKey<Item>?
) : RegistryEntry<Block, T>(key) {
    /**
     * Get the default block state instance.
     */
    val defaultState: BlockState get() = get().defaultBlockState()

    /**
     * If this had an item registered with it, return it.
     */
    val item: Item? get() = BuiltInRegistries.ITEM.getOptional(itemKey).getOrNull()

    /**
     * Get the [item] and return it as an [ItemStack].
     */
    val itemStack: ItemStack? get() = item?.defaultInstance

    /**
     * Get the item registered with this block, or throw an [IllegalStateException].
     */
    val itemOrThrow: Item
        get() = item ?: throw IllegalStateException("No BlockItem registered for block ${key.location()}!")

    /**
     * Create an [ItemStack] for the item registered with this block, or throw an [IllegalStateException].
     */
    val itemStackOrThrow: ItemStack get() = itemOrThrow.defaultInstance

    companion object {
        fun <T: Block> of(block: T): BlockEntry<T> {
            return BlockEntry(BuiltInRegistries.BLOCK.getResourceKey(block).get(), BuiltInRegistries.ITEM.getResourceKey(block.asItem()).getOrNull())
        }
    }

}
