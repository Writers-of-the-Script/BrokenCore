/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import com.google.gson.JsonObject
import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.resources.ResourceLocation

/**
 * Builder for block models, does not currently provide any additional
 * functionality over [ModelBuilder], purely a stub class with a concrete
 * generic.
 *
 * @see ModelProvider
 *
 * @see ModelBuilder
 */
class BlockModelBuilder(outputLocation: ResourceLocation, existingFileHelper: ExistingFileHelper) :
    ModelBuilder<BlockModelBuilder>(outputLocation, existingFileHelper)
