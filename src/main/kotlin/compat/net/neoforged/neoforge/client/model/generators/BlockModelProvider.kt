/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */
package compat.net.neoforged.neoforge.client.model.generators

import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation

/**
 * Stub class to extend for block model data providers, eliminates some
 * boilerplate constructor parameters.
 */
abstract class BlockModelProvider(output: PackOutput, id: ResourceLocation, existingFileHelper: ExistingFileHelper) :
    ModelProvider<BlockModelBuilder>(output, id, BLOCK_FOLDER, ::BlockModelBuilder, existingFileHelper) {
    override fun getName(): String {
        return "Block Models: ${id.namespace}"
    }
}
