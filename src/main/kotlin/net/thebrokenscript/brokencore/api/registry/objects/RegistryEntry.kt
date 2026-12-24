package net.thebrokenscript.brokencore.api.registry.objects

import com.mojang.datafixers.util.Either
import net.minecraft.core.Holder
import net.minecraft.core.HolderOwner
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.thebrokenscript.brokencore.api.platform.PlatformRegistries
import java.util.*
import java.util.function.Predicate
import java.util.function.Supplier
import java.util.stream.Stream
import kotlin.jvm.optionals.getOrNull

/**
 * A reference to an object that was registered.
 */
@Suppress("UNCHECKED_CAST", "OVERRIDE_DEPRECATION")
open class RegistryEntry<R, T : R>(val key: ResourceKey<R>) : Holder<R>, Supplier<T>, () -> T {
    /**
     * The [ResourceLocation] ID of this entry.
     */
    val id: ResourceLocation = key.location()

    /**
     * The actual [Holder] for the value.
     */
    protected var inner: Holder<R>? = null

    /**
     * Get the registry this object belongs to.
     */
    protected val registry get() = BuiltInRegistries.REGISTRY.get(key.registry()) as Registry<R>?

    /**
     * Attempt to bind a value ([Holder]) to this [RegistryEntry].
     */
    protected fun bind(): Holder<R>? {
        if (inner != null) return inner

        inner = registry?.getHolder(key)?.orElse(null)

        return inner
    }

    /**
     * Holder getter helper
     */
    fun asHolder(): Holder<R> = bindOrThrow()

    /**
     * Bind a value ([Holder]) to this [RegistryEntry], or throw an [IllegalStateException].
     */
    @Throws(IllegalStateException::class)
    protected fun bindOrThrow(): Holder<R> {
        inner?.let { return it }

        PlatformRegistries.INSTANCE.ensureRegistered()

        val reg = registry ?: throw IllegalStateException("Registry not present for $this: ${key.registry()}")

        val value = reg.getHolder(key).orElse(null)
            ?: throw IllegalStateException("Value not present in registry ${key.registry()} for $this: ${key.location()}")

        inner = value
        return value
    }

    // Overrides to make the inheritance happy :D

    @Suppress("WRONG_NULLABILITY_FOR_JAVA_OVERRIDE", "WRONG_TYPE_FOR_JAVA_OVERRIDE")
    override fun value(): R = bindOrThrow().value()
    override fun isBound() = bind()?.isBound ?: false
    override fun `is`(location: ResourceLocation) = location == key.location()
    override fun `is`(resourceKey: ResourceKey<R>) = resourceKey == key
    override fun `is`(predicate: Predicate<ResourceKey<R>>) = predicate.test(key)
    override fun `is`(tagKey: TagKey<R>) = bind()?.`is`(tagKey) ?: false

    @Suppress("DEPRECATION")
    override fun `is`(holder: Holder<R>) = bind()?.`is`(holder) ?: false
    override fun tags(): Stream<TagKey<R>> = bind()?.tags() ?: Stream.empty()
    override fun unwrap(): Either<ResourceKey<R>, R> = Either.left(key)
    override fun unwrapKey(): Optional<ResourceKey<R>> = Optional.of(key)
    override fun kind() = Holder.Kind.REFERENCE
    override fun canSerializeIn(owner: HolderOwner<R>) = bind()?.canSerializeIn(owner) ?: false
    override fun get(): T = bindOrThrow().value() as T

    override fun toString() = "RegistryEntry{$key}"
    override fun hashCode() = key.hashCode()

    override fun equals(other: Any?) = (other as? Holder<*>)?.let {
        it.kind() == Holder.Kind.REFERENCE && it.unwrapKey().getOrNull() == key
    } ?: false

    override operator fun invoke(): T = get()
}
