package net.thebrokenscript.brokencore.api.registry.objects

import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

/**
 * An extension of the [RegistryEntry] class for [Item] objects, adding various convenience methods.
 */
open class ItemEntry<T : Item>(key: ResourceKey<Item>) : RegistryEntry<Item, T>(key) {
    /**
     * Get this item as an [ItemStack].
     */
    val stack: ItemStack get() = ItemStack(get())
}
