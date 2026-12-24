package net.thebrokenscript.brokencore.api.registry.builders.item

import compat.net.neoforged.neoforge.client.model.generators.ItemModelProvider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item
import net.thebrokenscript.brokencore.api.registry.builders.BaseItemBuilder
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker

@RegistryDslMarker
class RecipeBuilder<T : Item, M : ItemModelProvider, S : BaseItemBuilder<T, M, S>>(private val parent: S) {
    private var builder: BaseRecipeBuilder? = null

    fun shaped(block: ShapedCraftingBuilder.() -> Unit) =
        ShapedCraftingBuilder().setup().apply(block).also { builder = it }

    fun shapeless(block: ShapelessCraftingBuilder.() -> Unit) =
        ShapelessCraftingBuilder().setup().apply(block).also { builder = it }

    private fun <T : BaseRecipeBuilder> T.setup() = apply {
        result = {
            BuiltInRegistries.ITEM.getOrThrow(ResourceKey.create(Registries.ITEM, this@RecipeBuilder.parent.id)).defaultInstance
        }
    }

    fun register() {
        val builder = builder ?: return

        parent.parent.data.recipes.register {
            parent.parent.data.recipes.accept(
                "data/${parent.id.namespace}/recipe/${parent.id.path}.json" to builder.asJson()
            )
        }
    }
}
