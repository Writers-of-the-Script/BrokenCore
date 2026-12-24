package net.thebrokenscript.brokencore.api.registry.biome_spawns

import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.biome.Biome

interface IBiomeSpawns {
    val spawnBiomeTag: TagKey<Biome>?
        get() = null

    val spawnBiome: ResourceKey<Biome>?
        get() = null

    val spawnWeight: Int
    val spawnMinCount: Int
    val spawnMaxCount: Int

    fun entityType(): EntityType<*>
}