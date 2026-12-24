package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker

@RegistryDslMarker
open class ItemTagsBuilder<T: Item>(protected val reg: BrokenReg, protected val item: Item) {
    fun vanillaTag(tag: TagKey<Item>) {
        reg.vanillaTag(Registries.ITEM, tag.location.path) { add(ResourceKey.create(Registries.ITEM, BuiltInRegistries.ITEM.getKey(item))) }
    }
}
