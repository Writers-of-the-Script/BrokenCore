package net.thebrokenscript.brokencore.api.registry

import net.minecraft.core.RegistrationInfo
import net.minecraft.core.WritableRegistry
import net.minecraft.resources.RegistryOps
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.registry.objects.DynamicContext
import org.jetbrains.annotations.ApiStatus

@ApiStatus.Internal
@Suppress("UNCHECKED_CAST")
object DynamicRegistryInjector {
    private class Pending<T : Any>(val key: ResourceKey<T>, val factory: (DynamicContext) -> T)

    // registry id -> entries, in registration order
    private val pending = LinkedHashMap<ResourceLocation, LinkedHashMap<ResourceKey<*>, Pending<*>>>()

    @Volatile
    private var locked = false

    @Synchronized
    fun <T : Any> add(key: ResourceKey<T>, factory: (DynamicContext) -> T) {

        check(!locked) { "Dynamic entry $key registered after registries were first loaded" }

        val forRegistry = pending.getOrPut(key.registry()) { linkedMapOf() }

        check(forRegistry.putIfAbsent(key, Pending(key, factory)) == null) { "Duplicate dynamic entry $key" }
    }

    @JvmStatic
    fun <E : Any> inject(
        registry: WritableRegistry<E>,
        lookup: RegistryOps.RegistryInfoLookup,
        errors: MutableMap<ResourceKey<*>, Exception>
    ) {
        locked = true
        val entries = pending[registry.key().location()] ?: return
        val ctx = DynamicContext(lookup)

        for (p in entries.values) {

            p as Pending<E>

            if (registry.containsKey(p.key.location())) continue // datapack overrides win

            try {
                registry.register(p.key, p.factory(ctx), RegistrationInfo.BUILT_IN)
            } catch (e: Exception) {
                errors[p.key] = e
            }
        }
    }
}