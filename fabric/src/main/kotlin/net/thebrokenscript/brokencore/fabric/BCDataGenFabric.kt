package net.thebrokenscript.brokencore.fabric

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.minecraft.core.HolderLookup
import net.minecraft.data.DataProvider
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CopyOnWriteArrayList

class BCDataGenFabric : DataGeneratorEntrypoint {
    internal class Entry(
        val modId: String,
        val factory: (FabricDataOutput, CompletableFuture<HolderLookup.Provider>) -> List<DataProvider>,
    )

    companion object {
        internal val providers = CopyOnWriteArrayList<Entry>()
    }

    override fun onInitializeDataGenerator(gen: FabricDataGenerator) {
        gen.createPack().addProvider(::GlobalDataProvider)
    }
}