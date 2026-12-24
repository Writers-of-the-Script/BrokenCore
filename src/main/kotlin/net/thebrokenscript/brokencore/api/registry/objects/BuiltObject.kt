package net.thebrokenscript.brokencore.api.registry.objects

import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.impl.registry.RegistrationHandler

/**
 * A holder for a built object that needs to be registered.
 */
class BuiltObject<R, T : R, E : RegistryEntry<R, T>>(
    /**
     * The registry this object should be registered to.
     */
    val registry: ResourceKey<Registry<R>>,

    /**
     * The ID the object that is going to be registered.
     */
    val id: ResourceLocation,

    /**
     * The function to get the built object.
     * This is so it can exist, even if it references things that haven't been registered yet.
     */
    private val getter: () -> T,

    /**
     * A callback that will be called when the entry is registered.
     */
    private val callback: (E) -> Unit,

    /**
     * The constructor for the [RegistryEntry] type.
     */
    private val entryCtor: (ResourceKey<R>) -> E
) {
    /**
     * Accepts a [RegistrationHandler] to register the entry itself.
     */
    fun accept(handler: RegistrationHandler) = handler.register(registry, id, getter, callback, entryCtor)

    /**
     * Get a [ResourceKey] that references the object in its parent [Registry].
     */
    @Suppress("UNCHECKED_CAST")
    fun key(): ResourceKey<R> = ResourceKey.create(registry, id)
}
