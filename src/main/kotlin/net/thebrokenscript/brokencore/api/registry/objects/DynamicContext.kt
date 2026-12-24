package net.thebrokenscript.brokencore.api.registry.objects

import net.minecraft.core.Holder
import net.minecraft.core.HolderGetter
import net.minecraft.core.Registry
import net.minecraft.resources.RegistryOps
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.biome.BiomeSource
import net.minecraft.world.level.biome.FixedBiomeSource

class DynamicContext internal constructor(private val lookup: RegistryOps.RegistryInfoLookup) {
    fun <T : Any> lookup(registry: ResourceKey<out Registry<out T>>): HolderGetter<T> =
        lookup.lookup<T>(registry)
            .orElseThrow { IllegalStateException("Registry ${registry.location()} is not available here") }
            .getter()

    fun <T : Any> holder(key: ResourceKey<T>): Holder<T> = lookup(key.registryKey()).getOrThrow(key)

    fun <T : Any> holder(entry: DynamicEntry<T>): Holder<T> = holder(entry.key)

    fun fixedBiome(key: ResourceKey<Biome>): BiomeSource = FixedBiomeSource(holder(key))

    fun fixedBiome(entry: DynamicEntry<Biome>): BiomeSource = fixedBiome(entry.key)
}