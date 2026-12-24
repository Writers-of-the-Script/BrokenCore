package net.thebrokenscript.brokencore.api.datagen.providers

import compat.net.neoforged.neoforge.client.model.generators.BlockStateProvider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.thebrokenscript.brokencore.api.platform.PlatformDatagen
import net.thebrokenscript.brokencore.api.registry.BrokenReg

class BCBlockStateProvider<B : Block>(output: PackOutput, private val parent: BrokenReg, id: ResourceLocation) :
    BlockStateProvider(
        output, id, PlatformDatagen.createFileHelper()
    ) {
    @Suppress("UNCHECKED_CAST")
    val block = BuiltInRegistries.BLOCK.getOrThrow(ResourceKey.create(Registries.BLOCK, id)) as B

    override fun registerStatesAndModels() {
        parent.data.blockModels += models().getJsons()
        parent.data.itemModels += itemModels().getJsons()
        parent.data.blockStates += getStateJsons()
    }
}