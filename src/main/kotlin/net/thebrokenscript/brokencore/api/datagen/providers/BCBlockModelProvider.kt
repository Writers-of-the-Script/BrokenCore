package net.thebrokenscript.brokencore.api.datagen.providers

import compat.net.neoforged.neoforge.client.model.generators.BlockModelProvider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.thebrokenscript.brokencore.api.platform.PlatformDatagen
import net.thebrokenscript.brokencore.api.registry.BrokenReg

/**
 * Stub class to extend for block model data providers, eliminates some
 * boilerplate constructor parameters.
 */
class BCBlockModelProvider<B : Block>(output: PackOutput, private val parent: BrokenReg, id: ResourceLocation) :
    BlockModelProvider(output, id, PlatformDatagen.createFileHelper()) {
    @Suppress("UNCHECKED_CAST")
    val block = BuiltInRegistries.BLOCK.getOrThrow(ResourceKey.create(Registries.BLOCK, id)) as B

    override fun registerModels() {
        parent.data.blockModels += getJsons()
    }
}