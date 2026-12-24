package net.thebrokenscript.brokencore.api.registry.builders.item

import com.google.gson.JsonElement
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.CraftingBookCategory
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker

@RegistryDslMarker
abstract class BaseRecipeBuilder {
    /**
     * The resulting item.
     */
    @JvmField
    var result: (() -> ItemStack)? = null

    /**
     * The recipe category.
     */
    @JvmField
    var category = CraftingBookCategory.MISC

    abstract fun asJson(): JsonElement
}