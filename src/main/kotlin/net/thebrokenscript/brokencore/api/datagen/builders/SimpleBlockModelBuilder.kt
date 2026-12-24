package net.thebrokenscript.brokencore.api.datagen.builders

import com.google.gson.JsonElement
import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.data.models.model.ModelLocationUtils
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.thebrokenscript.brokencore.api.util.system.modelPath

class SimpleBlockModelBuilder(
    block: Block,
    files: ExistingFileHelper,
    private val type: String,
    private val textures: Map<String, ResourceLocation>
) : BlockModelBuilderBase(block, files) {
    override fun build(): Map<String, JsonElement> = mapOf(
        ModelLocationUtils.getModelLocation(block).modelPath() to block().parent(existingModel(type))
            .apply { textures.forEach { texture(it.key, it.value) } }.toJson()
    )
}