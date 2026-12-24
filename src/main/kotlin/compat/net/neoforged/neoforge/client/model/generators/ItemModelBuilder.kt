/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import com.google.common.base.Preconditions
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.armortrim.TrimMaterial
import net.minecraft.world.item.armortrim.TrimMaterials

/**
 * Builder for item models, adds the ability to build overrides via
 * [.override].
 */
@Suppress("unused")
open class ItemModelBuilder(outputLocation: ResourceLocation, existingFileHelper: ExistingFileHelper) :
    ModelBuilder<ItemModelBuilder>(outputLocation, existingFileHelper) {
    protected var overrides: MutableList<OverrideBuilder> = mutableListOf()

    init {
        //add vanilla armor trims to the existing file helper
        for (trim in VANILLA_TRIM_MATERIALS) {
            this.existingFileHelper.trackGenerated(
                ResourceLocation.withDefaultNamespace("trims/items/boots_trim_" + trim.location().path),
                ModelProvider.TEXTURE
            )
            this.existingFileHelper.trackGenerated(
                ResourceLocation.withDefaultNamespace("trims/items/chestplate_trim_" + trim.location().path),
                ModelProvider.TEXTURE
            )
            this.existingFileHelper.trackGenerated(
                ResourceLocation.withDefaultNamespace("trims/items/helmet_trim_" + trim.location().path),
                ModelProvider.TEXTURE
            )
            this.existingFileHelper.trackGenerated(
                ResourceLocation.withDefaultNamespace("trims/items/leggings_trim_" + trim.location().path),
                ModelProvider.TEXTURE
            )
        }
    }

    fun override() = OverrideBuilder().also(overrides::add)

    /**
     * Get an existing override builder
     *
     * @param index the index of the existing override builder
     * @return the override builder
     * @throws IndexOutOfBoundsException if `` index is out of bounds
     */
    fun override(index: Int): OverrideBuilder {
        Preconditions.checkElementIndex(index, overrides.size, "override")

        return overrides[index]
    }

    override fun toJson(): JsonObject {
        val root = super.toJson()

        if (!overrides.isEmpty()) {
            val overridesJson = JsonArray()

            overrides.map { it.toJson() }.forEach { overridesJson.add(it) }

            root.add("overrides", overridesJson)
        }

        return root
    }

    inner class OverrideBuilder {
        private var model: ModelFile? = null
        private val predicates: MutableMap<ResourceLocation, Float> = linkedMapOf()

        fun model(model: ModelFile): OverrideBuilder {
            this.model = model
            model.assertExistence()
            return this
        }

        fun predicate(key: ResourceLocation, value: Float) = apply { predicates[key] = value }
        fun end() = this@ItemModelBuilder

        fun toJson(): JsonObject {
            val ret = JsonObject()
            val predicatesJson = JsonObject()

            predicates.forEach { (k, v) -> predicatesJson.addProperty(k.toString(), v) }

            ret.add("predicate", predicatesJson)
            ret.addProperty("model", model!!.location.toString())

            return ret
        }
    }

    companion object {
        private val VANILLA_TRIM_MATERIALS: List<ResourceKey<TrimMaterial>> = listOf(
            TrimMaterials.QUARTZ,
            TrimMaterials.IRON,
            TrimMaterials.NETHERITE,
            TrimMaterials.REDSTONE,
            TrimMaterials.COPPER,
            TrimMaterials.GOLD,
            TrimMaterials.EMERALD,
            TrimMaterials.DIAMOND,
            TrimMaterials.LAPIS,
            TrimMaterials.AMETHYST
        )
    }
}
