package net.thebrokenscript.brokencore.api.util

import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import kotlin.jvm.optionals.getOrNull

object RegistryUtil {
    @Suppress("UNCHECKED_CAST")
    fun <T> getRegistry(key: ResourceKey<Registry<T>>): Registry<T>? =
        BuiltInRegistries.REGISTRY.getOptional(key.location()).getOrNull() as Registry<T>?
}