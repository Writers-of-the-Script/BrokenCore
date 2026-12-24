package net.thebrokenscript.brokencore.api.registry.builders

import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.registry.objects.BuiltObject
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry
import net.thebrokenscript.brokencore.api.util.InstanceConsumer

/**
 * An abstract builder for a registered object.
 *
 * Most functions in this class are marked as "open", meaning they can be overridden by inheriting
 * classes. However, we recommend caution when doing so for many of these, since they may break some
 * features if done incorrectly!
 *
 * @param S The self type of the builder, which inherits [AbstractBuilder] (obviously).
 * @param R The actual type the registry will contain.
 * @param T The type of the object being built, which must inherit from [R].
 * @param E The type of the [RegistryEntry] being built.
 *
 * @param parent The parent [BrokenReg] instance.
 * @param registry The identifier of the [Registry] of type [R] that the built object will be registered to.
 */
@RegistryDslMarker
abstract class AbstractBuilder<S : AbstractBuilder<S, R, T, E>, R, T : R, E : RegistryEntry<R, T>>(
    val parent: BrokenReg, protected val registry: ResourceKey<Registry<R>>, protected val name: String
) {
    /**
     * Gets this [AbstractBuilder] as the [S] type.
     * This should be safe to do, unless you set [S] to be the wrong type, in which case we will make fun of you.
     */
    @Suppress("UNCHECKED_CAST")
    protected open val self: S get() = this as S

    /**
     * Builds the object we are trying to register.
     * This must be overridden by inheriting classes!
     */
    protected abstract fun createObject(): T

    /**
     * The [ResourceLocation] ID of the object we are trying to build.
     */
    open val id: ResourceLocation by lazy { parent.id(name) }

    /**
     * The [ResourceKey] for the object we are trying to build.
     */
    open val key: ResourceKey<R> by lazy { ResourceKey.create(registry, id) }

    /**
     * A callback for when the object is actually registered to its respective registry.
     */
    protected open fun onRegistered(entry: E) {}

    /**
     * The [BuiltObject] that will be registered.
     */
    protected open val builtObject: BuiltObject<R, T, E> by lazy {
        BuiltObject(
            registry, id, this::createObject, this::onRegistered, this::createEntry
        )
    }

    /**
     * Create the [RegistryEntry] ([E]) object for a registered object.
     */
    abstract fun createEntry(key: ResourceKey<R>): E

    /**
     * Adds the object to the global registration queue, and returns a [RegistryEntry] that points to it.
     */
    open fun register(): E = createEntry(parent.accept(builtObject))

    /**
     * Configure the builder in a nice DSL-like block, and call [register] afterward.
     */
    open fun configure(block: S.() -> Unit) = block(self).run { register() }

    /**
     * Configure the builder in a nice DSL-like block, and call [register] afterward.
     */
    fun configure(block: InstanceConsumer<S>) = configure { gluedApply(block) }
}
