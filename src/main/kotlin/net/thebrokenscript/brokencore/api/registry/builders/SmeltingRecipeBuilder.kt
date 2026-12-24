package net.thebrokenscript.brokencore.api.registry.builders

import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.util.InstanceConsumer

@RegistryDslMarker
open class SmeltingRecipeBuilder(
    val parent: BrokenReg, val name: String,
    @JvmField var input: ResourceLocation,
    /**
     * The thing you're making (duh)
     */
    @JvmField var result: ResourceLocation,

) {
    @JvmField var smelting: Boolean = true
    @JvmField var blasting: Boolean = false
    @JvmField var smoking: Boolean = false
    @JvmField var cookingTime: Int = 200
    @JvmField var blastingTime: Int = cookingTime / 2
    @JvmField var smokingTime: Int = cookingTime / 2
    @JvmField var experience: Double = 0.0
    val id: ResourceLocation by lazy { parent.id(name) }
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


    protected fun createJson(type: String, time: Int) = JsonObject().apply {
        addProperty("type", "minecraft:$type")

        group?.let { addProperty("group", it) }

        addProperty("category", category)

        add("experience", JsonPrimitive(experience))
        add("cookingtime", JsonPrimitive(time))
        add("ingredient", JsonObject().apply {
            addProperty("item", input.toString())
        })
        add("result", JsonObject().apply {
            addProperty("id", result.toString())
        })
    }

    open fun register() = also {
        if (smelting) parent.data.recipes.register {
            parent.data.recipes.accept("data/${id.namespace}/recipe/${id.path}.json" to createJson("smelting", cookingTime))
        }
        if (blasting) parent.data.recipes.register {
            parent.data.recipes.accept("data/${id.namespace}/recipe/${id.path}_blasting.json" to createJson("blasting", blastingTime))
        }
        if (smoking) parent.data.recipes.register {
            parent.data.recipes.accept("data/${id.namespace}/recipe/${id.path}_smoking.json" to createJson("smoking", smokingTime))
        }
    }

    /**
     * Configure the builder in a DSL-like block, and call [register] afterward.
     */
    open fun configure(block: SmeltingRecipeBuilder.() -> Unit) = block(this).run { register() }

    fun configure(block: InstanceConsumer<SmeltingRecipeBuilder>) = configure { gluedApply(block) }

}