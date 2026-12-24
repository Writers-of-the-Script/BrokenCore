package net.thebrokenscript.brokencore.fabric

import net.fabricmc.fabric.api.biome.v1.BiomeModifications
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.impl.registry.BCTags

fun BrokenReg.registerFabricBiomeSpawns() {
    biomeSpawns.forEach { entry ->
        val biome = entry.spawnBiome
        val tag = entry.spawnBiomeTag

        val selector = when {
            biome != null -> BiomeSelectors.includeByKey(biome)
            tag == BCTags.ANY_BIOME -> BiomeSelectors.all()
            tag != null -> BiomeSelectors.tag(tag)
            else -> error("No biome or biome tag specified")
        }

        BiomeModifications.addSpawn(
            selector,
            entry.entityType().category,
            entry.entityType(),
            entry.spawnWeight,
            entry.spawnMinCount,
            entry.spawnMaxCount
        )
    }
}