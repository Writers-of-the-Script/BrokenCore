package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.builders.interfaces.Localizer
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry

/**
 * A generic, simple, localized object builder.
 *
 * @param S The self type of the builder.
 * @param R The type of the registry.
 * @param T The type of the object being built.
 */
@RegistryDslMarker
open class SimpleLocalizedBuilder<S : SimpleLocalizedBuilder<S, R, T>, R, T : R>(
    parent: BrokenReg, registry: ResourceKey<Registry<R>>, name: String, private val ctor: () -> T, localizer: Localizer
) : AbstractBuilder<S, R, T, RegistryEntry<R, T>>(parent, registry, name) {
    private val localized = localizer.localize(id)

    /**
     * The localized name of the object, in `en_us`.
     */
    @JvmField
    var lang: String? = localized.second

    /**
     * Explicitly force the data generator to not generate language keys for this object.
     */
    fun noLang() = apply {
        lang = null
    }

    override fun createObject(): T = ctor()
    override fun createEntry(key: ResourceKey<R>): RegistryEntry<R, T> = RegistryEntry(key)

    override fun register(): RegistryEntry<R, T> = super.register().also {
        lang?.let { parent.data.lang[localized.first] = it }
    }
}
