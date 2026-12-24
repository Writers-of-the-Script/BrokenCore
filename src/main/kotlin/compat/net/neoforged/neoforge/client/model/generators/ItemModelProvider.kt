/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import java.util.*

/**
 * Stub class to extend for item model data providers, eliminates some
 * boilerplate constructor parameters.
 */
abstract class ItemModelProvider(output: PackOutput, id: ResourceLocation, existingFileHelper: ExistingFileHelper) :
    ModelProvider<ItemModelBuilder>(
        output, id, ITEM_FOLDER, ::ItemModelBuilder, existingFileHelper
    ) {
    fun key(item: Item): ResourceLocation = BuiltInRegistries.ITEM.getKey(item)
    fun key(item: Block): ResourceLocation = BuiltInRegistries.BLOCK.getKey(item)

    fun withExistingParent(item: Item, parent: String) = withExistingParent(key(item).toString(), parent)
    fun withExistingParent(item: Item, parent: ResourceLocation) = withExistingParent(key(item).toString(), parent)

    fun itemTexture(item: Item): ResourceLocation = ResourceLocation.fromNamespaceAndPath(
        key(item).namespace, ITEM_FOLDER + "/" + key(item).path
    )

    fun itemTexture(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(
        id.namespace, "$ITEM_FOLDER/$name"
    )

    fun basicItem(item: Item): ItemModelBuilder {
        return basicItem(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)))
    }

    fun basicItem(item: ResourceLocation): ItemModelBuilder {
        return getBuilder(item.toString()).parent(ModelFile.UncheckedModelFile("item/generated")).texture(
            "layer0", ResourceLocation.fromNamespaceAndPath(item.namespace, "item/" + item.path)
        )
    }

    fun basicItem(item: Item, tex: ResourceLocation): ItemModelBuilder {
        return basicItem(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)), tex)
    }

    fun basicItem(item: ResourceLocation, tex: ResourceLocation): ItemModelBuilder {
        return getBuilder(item.toString()).parent(ModelFile.UncheckedModelFile("item/generated")).texture(
            "layer0", tex
        )
    }

    fun handheldItem(item: Item): ItemModelBuilder {
        return handheldItem(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)))
    }

    fun handheldItem(item: ResourceLocation): ItemModelBuilder {
        return getBuilder(item.toString()).parent(ModelFile.UncheckedModelFile("item/handheld")).texture(
            "layer0", ResourceLocation.fromNamespaceAndPath(item.namespace, "item/" + item.path)
        )
    }

    fun spawnEggItem(item: Item): ItemModelBuilder {
        return spawnEggItem(Objects.requireNonNull(BuiltInRegistries.ITEM.getKey(item)))
    }

    fun spawnEggItem(item: ResourceLocation): ItemModelBuilder {
        return getBuilder(item.toString()).parent(ModelFile.UncheckedModelFile("item/template_spawn_egg"))
    }

    fun simpleBlockItem(block: Block): ItemModelBuilder {
        return simpleBlockItem(Objects.requireNonNull(BuiltInRegistries.BLOCK.getKey(block)))
    }

    fun simpleBlockItem(block: ResourceLocation): ItemModelBuilder {
        return withExistingParent(
            block.toString(), ResourceLocation.fromNamespaceAndPath(block.namespace, "block/" + block.path)
        )
    }

    fun musicDisc(item: Item) =
        withExistingParent(key(item).toString(), "item/template_music_disc").texture("layer0", itemTexture(item))

    override fun getName(): String {
        return "Item Models: " + this@ItemModelProvider.id
    }
}
