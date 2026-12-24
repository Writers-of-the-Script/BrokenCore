package net.thebrokenscript.brokencore.api.registry.builders.item

import com.google.gson.JsonElement
import com.mojang.serialization.JsonOps
import net.minecraft.core.Holder
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.ShapedRecipe
import net.minecraft.world.item.crafting.ShapedRecipePattern
import net.thebrokenscript.brokencore.api.dsl.encodeOrThrow
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker

@RegistryDslMarker
class ShapedCraftingBuilder : BaseRecipeBuilder() {
    /**
     * Ingredient key characters mapped to a provider for an ingredient.
     */
    @JvmField
    var ingredients = mutableMapOf<Char, () -> Ingredient>()

    fun ingredient(key: Char, ingredient: Ingredient) = apply { ingredients[key] = { ingredient } }
    fun ingredient(key: Char, ingredient: IngredientProvider) = apply { ingredients[key] = ingredient::provide }
    fun ingredient(key: Char, item: ItemLikeProvider) = apply { ingredients[key] = { Ingredient.of(item.provide()) } }
    fun ingredient(key: Char, item: ItemStackProvider) = apply { ingredients[key] = { Ingredient.of(item.provide()) } }
    fun ingredient(key: Char, item: Holder<Item>) = apply { ingredients[key] = { Ingredient.of(item.value()) } }
    fun ingredient(key: Char, tag: TagKey<Item>) = apply { ingredients[key] = { Ingredient.of(tag) } }

    /**
     * The recipe pattern, as an array, with each element being a row.
     */
    @JvmField
    var pattern = arrayOf("   ", "   ", "   ")

    fun asPattern(): ShapedRecipePattern = ShapedRecipePattern.of(ingredients.mapValues { it.value() }, *pattern)

    @Suppress("TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
    fun asRecipe(): ShapedRecipe =
        ShapedRecipe("", category, asPattern(), checkNotNull(result) { "Result must not be null!" }())

    override fun asJson(): JsonElement = ShapedRecipe.CODEC.encodeOrThrow(JsonOps.INSTANCE, asRecipe())
}
