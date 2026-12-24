package net.thebrokenscript.brokencore.api.registry.builders.item

import com.google.gson.JsonElement
import com.mojang.serialization.JsonOps
import net.minecraft.core.Holder
import net.minecraft.core.NonNullList
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.ShapelessRecipe
import net.thebrokenscript.brokencore.api.dsl.encodeOrThrow
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker

@RegistryDslMarker
class ShapelessCraftingBuilder : BaseRecipeBuilder() {
    /**
     * The ingredients for the recipe.
     */
    @JvmField
    var ingredients = mutableListOf<() -> Ingredient>()

    fun ingredient(ingredient: Ingredient) = apply { ingredients.add { ingredient } }
    fun ingredient(ingredient: IngredientProvider) = apply { ingredients.add(ingredient::provide) }
    fun ingredient(item: ItemLikeProvider) = apply { ingredients.add { Ingredient.of(item.provide()) } }
    fun ingredient(item: ItemStackProvider) = apply { ingredients.add { Ingredient.of(item.provide()) } }
    fun ingredient(item: Holder<Item>) = apply { ingredients.add { Ingredient.of(item.value()) } }
    fun ingredient(tag: TagKey<Item>) = apply { ingredients.add { Ingredient.of(tag) } }

    @Suppress("TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
    fun asRecipe() = ShapelessRecipe(
        "",
        category,
        checkNotNull(result) { "Result must not be null!" }(),
        NonNullList.of(null, *ingredients.map { it() }.toTypedArray())
    )

    override fun asJson(): JsonElement = ShapelessRecipe.CODEC.encodeOrThrow(JsonOps.INSTANCE, asRecipe())
}