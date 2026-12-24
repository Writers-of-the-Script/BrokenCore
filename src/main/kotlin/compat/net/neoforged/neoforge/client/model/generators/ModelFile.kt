/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import com.google.common.base.Preconditions
import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.BCApi

abstract class ModelFile protected constructor(var uncheckedLocation: ResourceLocation) {
    protected abstract fun exists(): Boolean

    val location: ResourceLocation get() = assertExistence().run { uncheckedLocation }

    /**
     * Assert that this model exists.
     *
     * @throws IllegalStateException if this model does not exist
     */
    fun assertExistence() {
        if (uncheckedLocation.namespace == BCApi.MOD_ID) return // devenv fix because datagen resources ;-;

        Preconditions.checkState(exists(), "Model at %s does not exist", this.uncheckedLocation)
    }

    class UncheckedModelFile(location: ResourceLocation) : ModelFile(location) {
        constructor(location: String) : this(ResourceLocation.parse(location))

        override fun exists(): Boolean = true
    }

    class ExistingModelFile(location: ResourceLocation, private val existingHelper: ExistingFileHelper) :
        ModelFile(location) {
        override fun exists(): Boolean = if (this.uncheckedLocation.path.contains(".")) existingHelper.exists(
            this.uncheckedLocation, ModelProvider.MODEL_WITH_EXTENSION
        )
        else existingHelper.exists(this.uncheckedLocation, ModelProvider.MODEL)
    }
}
