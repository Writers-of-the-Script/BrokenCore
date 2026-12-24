package net.thebrokenscript.brokencore.api.datagen.util

import com.google.gson.JsonElement
import compat.net.neoforged.neoforge.client.model.generators.BlockModelBuilder
import compat.net.neoforged.neoforge.client.model.generators.ModelFile
import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.resources.ResourceLocation

abstract class ModelBuilderBase(protected val files: ExistingFileHelper) {
    fun block() = BlockModelBuilder(ResourceLocation.parse("empty"), files)

    fun existingModel(loc: String) = existingModel(ResourceLocation.parse(loc))
    fun existingModel(loc: ResourceLocation) = ModelFile.ExistingModelFile(loc, files)

    fun uncheckedModel(loc: String) = uncheckedModel(ResourceLocation.parse(loc))
    fun uncheckedModel(loc: ResourceLocation) = ModelFile.UncheckedModelFile(loc)

    abstract fun build(): Map<String, JsonElement>
}