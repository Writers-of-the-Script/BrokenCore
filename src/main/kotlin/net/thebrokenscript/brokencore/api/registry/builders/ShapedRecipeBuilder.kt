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


/**
 * A builder for shaped recipes.
 * Does not use [AbstractBuilder] like other builders do,
 * because recipes are pure JSON and have no corresponding game entries.
 */
@RegistryDslMarker
open class ShapedRecipeBuilder(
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
     * Shaped recipes are made of 3 rows of strings.
     * Each row contains up to 3 keys for an item.
     * Empty spots should just be a space.
     * Any recipe not using the full grid will automatically work from any place.
     * Only the SHAPE is needed.
     */
    protected val pattern = mutableListOf<String>()

    /**
     * The corresponding keys for the pattern.
     * Keys are represented with any char & the matching item.
     * Any char is legal except for space.
     * ```
     * # is often used for base material, like the door items are made with
     * ##
     * ##
     * ##
     * ```
     * Where # = Items.PLANKS (or whatever material. You get the picture.)
     */
    protected val keys = mutableMapOf<Char, RecipeKey>()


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
     * Adds the rows to the crafting pattern
     */
    fun row(rowPattern: String) = apply { pattern.add(rowPattern) }

    /**
     * Binds the appropriate item to the key used
     */
    fun key(char: Char, item: ResourceLocation) = apply { keys[char] = RecipeKey.ItemKey(item) }

    fun key(char: Char, tag: TagKey<Item>) = apply { keys[char] = RecipeKey.TagKeyEntry(tag) }

    /**
     * jsons were made by the DEVIL
     * to punish me specifically
     */
    protected fun createJson() = JsonObject().apply {
        addProperty("type", "minecraft:crafting_shaped")

        group?.let { addProperty("group", it) }

        addProperty("category", category)

        add("pattern", JsonArray().apply { pattern.forEach { add(it) } })

        add("key", JsonObject().apply {
            keys.forEach { (char, key) ->
                add(char.toString(), key.toJson())
            }
        })

        add("result", JsonObject().apply {
            addProperty("id", result.toString())
            if (count > 1) addProperty("count", count)
        })
    }

    /**
     * Registers the recipe with the parent [BrokenReg] and its data generator
     */
    open fun register() = also {
        parent.data.recipes.register {
            parent.data.recipes.accept("data/${id.namespace}/recipe/${id.path}.json" to createJson())
        }
    }

    /**
     * Configure the builder in a DSL-like block, and call [register] afterward.
     */
    open fun configure(block: ShapedRecipeBuilder.() -> Unit) = block(this).run { register() }

    fun configure(block: InstanceConsumer<ShapedRecipeBuilder>) = configure { gluedApply(block) }
}