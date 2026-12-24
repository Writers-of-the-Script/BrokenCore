package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry

/**
 * A simple builder object.
 * This only exists so inheritors don't have to deal with as many generics. :P
 */
@RegistryDslMarker
abstract class SimpleBuilder<S : SimpleBuilder<S, T>, T>(
    parent: BrokenReg, registry: ResourceKey<Registry<T>>, name: String
) : AbstractBuilder<S, T, T, RegistryEntry<T, T>>(
    parent, registry, name
) {
    override fun createEntry(key: ResourceKey<T>): RegistryEntry<T, T> = RegistryEntry(key)
}
