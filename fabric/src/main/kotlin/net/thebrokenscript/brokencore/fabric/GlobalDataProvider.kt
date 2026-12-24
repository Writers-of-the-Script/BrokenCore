package net.thebrokenscript.brokencore.fabric

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput
import net.minecraft.core.HolderLookup
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import java.util.concurrent.CompletableFuture

class GlobalDataProvider(
    private val out: FabricDataOutput,
    private val registries: CompletableFuture<HolderLookup.Provider>,
) : DataProvider {

    override fun run(output: CachedOutput): CompletableFuture<*> {
        val providers = BCDataGenFabric.providers
            .filter { it.modId == out.modId }
            .flatMap { it.factory(out, registries) }

        var chain: CompletableFuture<*> = CompletableFuture.completedFuture(null)
        for (provider in providers) {
            chain = chain.thenCompose { provider.run(output) }
        }
        return chain
    }

    override fun getName(): String = "BrokenCore Data Provider (${out.modId})"
}