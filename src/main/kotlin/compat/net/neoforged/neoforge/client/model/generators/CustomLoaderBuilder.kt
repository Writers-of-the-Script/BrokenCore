/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import com.google.common.base.Preconditions
import com.google.gson.JsonObject
import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.resources.ResourceLocation

abstract class CustomLoaderBuilder<T : ModelBuilder<T>>
/**
 * @param loaderId            The ID of the associated geometry loader
 * @param parent              The parent [ModelBuilder]
 * @param existingFileHelper  The [ExistingFileHelper]
 * @param allowInlineElements Whether the loader supports inline vanilla elements and as such can fall back to vanilla loading
 * with some degradation if the loader does not exist and is marked as optional in the model
 */
protected constructor(
    val loaderId: ResourceLocation,
    protected val parent: T,
    protected val existingFileHelper: ExistingFileHelper,
    val allowInlineElements: Boolean
) {
    protected val visibility: MutableMap<String?, Boolean?> = linkedMapOf()
    private var optional = false

    fun visibility(partName: String, show: Boolean): CustomLoaderBuilder<T> {
        this.visibility[partName] = show
        return this
    }

    /**
     * Mark the custom loader as optional for this model to allow it to be loaded through vanilla paths
     * if the loader is not present
     */
    fun optional(): CustomLoaderBuilder<T> {
        Preconditions.checkState(
            allowInlineElements, "Only loaders with support for inline elements can be marked as optional"
        )

        this.optional = true
        return this
    }

    fun end() = parent

    fun toJson(json: JsonObject): JsonObject {
        if (optional) {
            val loaderObj = JsonObject()

            loaderObj.addProperty("id", loaderId.toString())
            loaderObj.addProperty("optional", true)
            json.add("loader", loaderObj)
        } else {
            json.addProperty("loader", loaderId.toString())
        }

        if (!visibility.isEmpty()) {
            val visibilityObj = JsonObject()

            for (entry in visibility.entries) {
                visibilityObj.addProperty(entry.key, entry.value)
            }

            json.add("visibility", visibilityObj)
        }

        return json
    }
}
