package net.thebrokenscript.brokencore.api.registry.objects

import net.minecraft.core.Holder
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey

/**
 * A built tag object. This is mostly used internally for passing around objects during data generation.
 */
class TagObject<T>(val key: TagKey<T>, val entries: MutableList<Holder<T>>, val tagEntries: MutableList<TagKey<T>>, val optionalEntries: MutableList<ResourceLocation> = mutableListOf(), val keyEntries: MutableList<ResourceKey<T>> = mutableListOf())