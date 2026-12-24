package net.thebrokenscript.brokencore.impl.registry

import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry

/**
 * Performs the actual registration of an object.
 * This may happen with a queue, direct registration, or other methods.
 * This is designed to be used in multiplatform situations.
 */
interface RegistrationHandler {
    /**
     * Register an object of type [T] to the registry of type [R] (identified by its key, [registry]), identified by its [id].
     * It will execute the [getter] when it is ready to be registered, and once registered, will execute the [callback].
     */
    fun <R, T : R, E : RegistryEntry<R, T>> register(
        registry: ResourceKey<Registry<R>>,
        id: ResourceLocation,
        getter: () -> T,
        callback: (E) -> Unit,
        entryCtor: (ResourceKey<R>) -> E
    ): E
}