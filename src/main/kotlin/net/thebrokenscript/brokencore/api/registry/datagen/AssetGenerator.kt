package net.thebrokenscript.brokencore.api.registry.datagen

import net.minecraft.data.CachedOutput
import net.minecraft.data.PackOutput
import net.thebrokenscript.brokencore.api.datagen.DataConsumer
import net.thebrokenscript.brokencore.api.datagen.data.AssetManager
import net.thebrokenscript.brokencore.api.registry.BrokenReg

/**
 * A simple asset generator, using the [AssetManager] to store files to generate.
 */
open class AssetGenerator(output: PackOutput, parent: BrokenReg) : RegGenerator(output, parent),
    DataConsumer<AssetManager> {
    override suspend fun generate(cache: CachedOutput) {
        cache.saveJsons(parent.data.get(javaClass, ::AssetManager).files)
    }
}
