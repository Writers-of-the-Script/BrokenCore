package net.thebrokenscript.brokencore.api.datagen.builders

import com.google.gson.JsonElement
import compat.net.neoforged.neoforge.client.model.generators.BlockModelBuilder
import compat.net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.data.models.blockstates.MultiVariantGenerator
import net.minecraft.data.models.blockstates.PropertyDispatch
import net.minecraft.data.models.blockstates.Variant
import net.minecraft.data.models.blockstates.VariantProperties
import net.minecraft.data.models.model.ModelLocationUtils
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.SlabType
import net.thebrokenscript.brokencore.api.util.system.assetPath
import net.thebrokenscript.brokencore.api.util.system.modelPath

class SlabBuilder(block: Block, files: ExistingFileHelper) : BlockModelBuilderBase(block, files) {
    var top: BlockModelBuilder? = null
    var bottom: BlockModelBuilder? = null
    var double: BlockModelBuilder? = null

    fun simple(tex: ResourceLocation) = apply {
        bottom = block()
            .parent(existingModel("block/slab"))
            .texture("bottom", tex)
            .texture("side", tex)
            .texture("top", tex)

        top = block()
            .parent(existingModel("block/slab_top"))
            .texture("bottom", tex)
            .texture("side", tex)
            .texture("top", tex)

        double = block()
            .parent(existingModel("block/cube_all"))
            .texture("all", tex)
    }

    override fun build(): Map<String, JsonElement> = mutableMapOf<String, JsonElement>().apply {
        val topLoc = if (top != null) ModelLocationUtils.getModelLocation(block, "_top") else null
        val bottomLoc = if (bottom != null) ModelLocationUtils.getModelLocation(block, "_bottom") else null
        val doubleLoc = if (double != null) ModelLocationUtils.getModelLocation(block, "_double") else null

        val topPath = topLoc?.modelPath()
        val bottomPath = bottomLoc?.modelPath()
        val doublePath = doubleLoc?.modelPath()

        val fallback =
            bottomLoc ?: topLoc ?: doubleLoc ?: throw IllegalStateException("Block has no models to generate!")

        top?.let { this[topPath!!] = it.toJson() }
        bottom?.let { this[bottomPath!!] = it.toJson() }
        double?.let { this[doublePath!!] = it.toJson() }

        val state = MultiVariantGenerator.multiVariant(block).apply {
            with(PropertyDispatch.property(BlockStateProperties.SLAB_TYPE).apply {
                select(SlabType.TOP, Variant.variant().with(VariantProperties.MODEL, topLoc ?: fallback))
                select(SlabType.BOTTOM, Variant.variant().with(VariantProperties.MODEL, bottomLoc ?: fallback))
                select(SlabType.DOUBLE, Variant.variant().with(VariantProperties.MODEL, doubleLoc ?: fallback))
            })
        }

        this[BlockGen.blockId(block).assetPath("blockstates", ".json")] = state.get()
    }

    companion object {
        fun create(block: Block, files: ExistingFileHelper, config: SlabBuilder.() -> Unit) =
            SlabBuilder(block, files).apply(config).build()
    }
}