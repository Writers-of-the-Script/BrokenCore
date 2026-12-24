package net.thebrokenscript.brokencore.api.registry.builders.item

import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.level.ItemLike

/**
 * A custom functional interface for a getter for [ItemLike]s.
 *
 * This exists because of type erasure, since otherwise overloading would cause errors.
 */
fun interface ItemLikeProvider {
    fun provide(): ItemLike
}

/**
 * A custom functional interface for a getter for [ItemStack]s.
 *
 * This exists because of type erasure, since otherwise overloading would cause errors.
 */
fun interface ItemStackProvider {
    fun provide(): ItemStack
}

/**
 * A custom functional interface for a getter for [Ingredient]s.
 *
 * This exists because of type erasure, since otherwise overloading would cause errors.
 */
fun interface IngredientProvider {
    fun provide(): Ingredient
}
