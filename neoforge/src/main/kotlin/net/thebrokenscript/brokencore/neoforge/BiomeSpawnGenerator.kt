package net.thebrokenscript.brokencore.neoforge

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.impl.registry.BCTags
import java.util.concurrent.CompletableFuture

class BiomeSpawnGenerator(
    output: PackOutput,
    private val reg: BrokenReg
) : DataProvider {

    private val pathProvider = output.createPathProvider(
        PackOutput.Target.DATA_PACK,
        "neoforge/biome_modifier"
    )

    override fun run(cache: CachedOutput): CompletableFuture<*> {
        val futures = mutableListOf<CompletableFuture<*>>()

        reg.biomeSpawns.forEach { entry ->
            val loc = BuiltInRegistries.ENTITY_TYPE.getKey(entry.entityType())
            val path = pathProvider.json(
                ResourceLocation.fromNamespaceAndPath(
                    loc.namespace,
                    "spawns/${loc.path}"
                )
            )

            val biome = entry.spawnBiome
            val tag = entry.spawnBiomeTag

            require((biome == null) != (tag == null)) {
                "Exactly one biome or biome tag must be specified for $loc"
            }

            val json = JsonObject().apply {
                addProperty("type", "neoforge:add_spawns")

                when {
                    biome != null -> {
                        addProperty("biomes", biome.location().toString())
                    }

                    tag == BCTags.ANY_BIOME -> {
                        add("biomes", JsonObject().apply {
                            addProperty("type", "neoforge:any")
                        })
                    }

                    tag != null -> {
                        addProperty("biomes", "#${tag.location()}")
                    }
                }

                add("spawners", JsonArray().apply {
                    add(JsonObject().apply {
                        addProperty("type", loc.toString())
                        addProperty("weight", entry.spawnWeight)
                        addProperty("minCount", entry.spawnMinCount)
                        addProperty("maxCount", entry.spawnMaxCount)
                    })
                })
            }

            futures.add(DataProvider.saveStable(cache, json, path))
        }

        return CompletableFuture.allOf(*futures.toTypedArray())
    }

    override fun getName() = "Biome Spawn Generator (${reg.modId})"
}