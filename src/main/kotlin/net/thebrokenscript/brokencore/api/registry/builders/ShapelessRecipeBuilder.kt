package net.thebrokenscript.brokencore.api.registry.builders

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.builders.interfaces.RecipeKey
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.util.InstanceConsumer

@RegistryDslMarker
open class ShapelessRecipeBuilder(
    val parent: BrokenReg, val name: String,

    /**
     * The thing you're making (duh)
     */
    @JvmField var result: ResourceLocation,

    /**
     * The amount of stuff you get.
     */
    @JvmField var count: Int = 1
) {
    val id: ResourceLocation by lazy { parent.id(name) }

    /**
     * Shapeless recipes don't use patterns, so instead its just a list of ingredients
     * Takes in a [RecipeKey] which allows for both items & tags
     */
    protected val ingredients = mutableListOf<RecipeKey>()

    /**
     * Category for the recipe book.
     * Mandatory for the recipe to work, but nobody actually uses it so don't bother lol
     * But if for some reason you really really want to, the valid values are:
     * building, redstone, equipment, and misc
     * Four whole ass categories for making stuff. Good work, mojank.
     */
    @JvmField
    var category: String = "misc"

    /**
     * An optional grouping for the recipe book
     * Also not really used
     */
    @JvmField
    var group: String? = null

    /**
     * A simple list of ingredients.
     * Unlike [ShapedRecipeBuilder], does not use patterns.
     * Items are put in any position
     * Hence why its called "shapeless", you goofball.
     */
    fun ingredients(item: ResourceLocation) = apply { ingredients.add(RecipeKey.ItemKey(item)) }

    fun ingredients(tag: TagKey<Item>) = apply { ingredients.add(RecipeKey.TagKeyEntry(tag)) }

    /**
     * Easier than shaped builder
     * but i still really hate jsons </3
     */
    protected fun createJson() = JsonObject().apply {
        addProperty("type", "minecraft:crafting_shapeless")

        group?.let { addProperty("group", it) }

        addProperty("category", category)

        add("ingredients", JsonArray().apply {
            ingredients.forEach { add(it.toJson()) }
        })

        add("result", JsonObject().apply {
            addProperty("id", result.toString())
            if (count > 1) addProperty("count", count)
        })
    }

    open fun register() = also {
        parent.data.recipes.register {
            parent.data.recipes.accept("data/${id.namespace}/recipe/${id.path}.json" to createJson())
        }
    }

    /**
     * Configure the builder in a DSL-like block, and call [register] afterward.
     */
    open fun configure(block: ShapelessRecipeBuilder.() -> Unit) = block(this).run { register() }

    fun configure(block: InstanceConsumer<ShapelessRecipeBuilder>) = configure { gluedApply(block) }
}