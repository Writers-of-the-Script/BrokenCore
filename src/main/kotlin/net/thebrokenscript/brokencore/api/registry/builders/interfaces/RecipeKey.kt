package net.thebrokenscript.brokencore.api.registry.builders.interfaces

import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item

/**
 * Interface for adding both tags and items to recipe builders
 *
 */
interface RecipeKey {
    fun toJson(): JsonObject

    class ItemKey(val id: ResourceLocation) : RecipeKey {
        override fun toJson() = JsonObject().apply { addProperty("item", id.toString()) }
    }

    class TagKeyEntry(val tag: TagKey<Item>) : RecipeKey {
        override fun toJson() = JsonObject().apply { addProperty("tag", tag.location().toString()) }
    }
}