package net.thebrokenscript.brokencore.api.registry.datagen

import net.minecraft.data.CachedOutput
import net.minecraft.data.PackOutput
import net.thebrokenscript.brokencore.api.datagen.DataConsumer
import net.thebrokenscript.brokencore.api.datagen.data.ConstructedAssetManager
import net.thebrokenscript.brokencore.api.registry.BrokenReg

/**
 * A simple data consumer/generator that takes files from a parent [BrokenReg] instance (which are linked via class reference to this),
 * and writes them to the output.
 */
abstract class ConstructedAssetGenerator(output: PackOutput, parent: BrokenReg) : RegGenerator(output, parent),
    DataConsumer<ConstructedAssetManager> {
    override suspend fun generate(cache: CachedOutput) {
        val data = parent.data.get(javaClass, ::ConstructedAssetManager)

        data.constructAll(output)
        cache.saveJsons(data.files)
    }
}
