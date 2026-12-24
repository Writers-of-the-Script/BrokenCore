package net.thebrokenscript.brokencore.api.registry.util

import net.minecraft.core.Holder
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.TagKey
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.objects.TagObject
import net.thebrokenscript.brokencore.api.util.InstanceConsumer
import kotlin.jvm.optionals.getOrNull

/**
 * A simple builder for a Minecraft tag.
 * This tag file will be generated using the data generator, but entries can be added here.
 */
open class TagBuilder<T>(
    private val owner: BrokenReg,
    private val registryKey: ResourceKey<out Registry<T>>,
    private val name: String
) {
    /**
     * Whether to replace all contents (if any) in the tag.
     */
    @JvmField
    var replace = false

    /**
     * A list of objects to add to the tag.
     */
    protected val entries = mutableListOf<Holder<T>>()

    /**
     * A list of optional [ResourceLocation] to add to the tag.
     */
    protected val optionalEntries = mutableListOf<ResourceLocation>()

    /**
     * A list of tags to add to the tag. Effectively this will recursively add all of their contents to this tag.
     * This is vanilla behavior (try placing a '#' in front of an ID in a tag file).
     */
    protected val tagEntries = mutableListOf<TagKey<T>>()

    /**
     * A list of [ResourceKey]s to add to the tag. Used for registries (like biomes) where only a [ResourceKey]
     * is available and a real registered instance can't be resolved at datagen time.
     */
    protected val keyEntries = mutableListOf<ResourceKey<T>>()

    /**
     * Lazily resolves the actual [Registry] instance backing [registryKey], for registries that are
     * built-in and thus have real instances available (e.g. entity types, blocks, items).
     * Returns `null` for dynamic/datapack registries (e.g. biomes) that have no static instance.
     */
    @Suppress("UNCHECKED_CAST")
    private fun resolveRegistry(): Registry<T>? = BuiltInRegistries.REGISTRY.get(registryKey.location()) as? Registry<T>

    // Various methods for adding entries :)
    open fun add(vararg entries: Holder<T>) = apply { this.entries.addAll(entries) }
    open fun add(vararg tags: TagKey<T>) = apply { this.tagEntries.addAll(tags) }
    open fun add(vararg keys: ResourceKey<T>) = apply { this.keyEntries.addAll(keys) }
    open fun add(vararg entries: T & Any) = apply {
        val registry = resolveRegistry() ?: return@apply
        this.entries.addAll(entries.mapNotNull {
            registry.getResourceKey(it).map { key -> Holder.Reference.createStandAlone(registry.holderOwner(), key) }
                .getOrNull()
        })
    }

    open fun addOptional(vararg locations: ResourceLocation) = apply {
        optionalEntries.addAll(locations)
    }

    operator fun plusAssign(entry: T & Any): Unit = run { add(entry) }
    operator fun plusAssign(entry: Holder<T>): Unit = run { add(entry) }
    operator fun plusAssign(tagKey: TagKey<T>): Unit = run { add(tagKey) }
    operator fun plusAssign(key: ResourceKey<T>): Unit = run { add(key) }
    operator fun plusAssign(entry: Array<T & Any>): Unit = run { add(*entry) }
    operator fun plusAssign(entry: Array<Holder<T>>): Unit = run { add(*entry) }
    operator fun plusAssign(tagKey: Array<TagKey<T>>): Unit = run { add(*tagKey) }
    operator fun plusAssign(keys: Array<ResourceKey<T>>): Unit = run { add(*keys) }

    /**
     * Register the tag to the [BrokenReg] instance and return a [TagKey].
     */
    open fun register(): TagKey<T> = TagKey.create(registryKey, owner.id(name)).also {
        owner.data.tags += TagObject(it, entries, tagEntries, optionalEntries, keyEntries)
    }

    /**
     * Configure the builder in a nice DSL-like block, and call [register] afterward.
     */
    open fun configure(block: TagBuilder<T>.() -> Unit) = block(this).run { register() }

    /**
     * Configure the builder in a nice DSL-like block, and call [register] afterward.
     */
    fun configure(block: InstanceConsumer<TagBuilder<T>>) = configure { gluedApply(block) }
}

class VanillaTagBuilder<T>(
    val owner: BrokenReg,
    val registryKey: ResourceKey<out Registry<T>>,
    val name: String
) {
    /**
     * Whether to replace all contents (if any) in the tag.
     */
    @JvmField
    var replace = false

    /**
     * A list of objects to add to the tag.
     */
    private val entries = mutableListOf<Holder<T>>()

    /**
     * A list of optional [ResourceLocation] to add to the tag.
     */
    private val optionalEntries = mutableListOf<ResourceLocation>()

    /**
     * A list of tags to add to the tag. Effectively this will recursively add all of their contents to this tag.
     * This is vanilla behavior (try placing a '#' in front of an ID in a tag file).
     */
    private val tagEntries = mutableListOf<TagKey<T>>()

    /**
     * A list of [ResourceKey]s to add to the tag. Used for registries (like biomes) where only a [ResourceKey]
     * is available and a real registered instance can't be resolved at datagen time.
     */
    private val keyEntries = mutableListOf<ResourceKey<T>>()

    /**
     * Lazily resolves the actual [Registry] instance backing [registryKey], for registries that are
     * built-in and thus have real instances available (e.g. entity types, blocks, items).
     * Returns `null` for dynamic/datapack registries (e.g. biomes) that have no static instance.
     */
    @Suppress("UNCHECKED_CAST")
    private fun resolveRegistry(): Registry<T>? = BuiltInRegistries.REGISTRY.get(registryKey.location()) as? Registry<T>

    // Various methods for adding entries :)
    fun add(vararg entries: Holder<T>) = apply { this.entries.addAll(entries) }
    fun add(vararg tags: TagKey<T>) = apply { this.tagEntries.addAll(tags) }
    fun add(vararg keys: ResourceKey<T>) = apply { this.keyEntries.addAll(keys) }
    fun add(vararg entries: T & Any) = apply {
        val registry = resolveRegistry() ?: return@apply
        this.entries.addAll(entries.mapNotNull {
            registry.getResourceKey(it).map { key -> Holder.Reference.createStandAlone(registry.holderOwner(), key) }
                .getOrNull()
        })
    }

    fun addOptional(vararg locations: ResourceLocation) = apply {
        optionalEntries.addAll(locations)
    }

    operator fun plusAssign(entry: T & Any): Unit = run { add(entry) }
    operator fun plusAssign(entry: Holder<T>): Unit = run { add(entry) }
    operator fun plusAssign(tagKey: TagKey<T>): Unit = run { add(tagKey) }
    operator fun plusAssign(key: ResourceKey<T>): Unit = run { add(key) }
    operator fun plusAssign(entry: Array<T & Any>): Unit = run { add(*entry) }
    operator fun plusAssign(entry: Array<Holder<T>>): Unit = run { add(*entry) }
    operator fun plusAssign(tagKey: Array<TagKey<T>>): Unit = run { add(*tagKey) }
    operator fun plusAssign(keys: Array<ResourceKey<T>>): Unit = run { add(*keys) }

    /**
     * Register the tag to the [BrokenReg] instance and return a [TagKey].
     */
    @Suppress("UNCHECKED_CAST")
    fun register(): TagKey<T> {
        val identifier = "${registryKey.location()}:${owner.modId}:$name"
        val key = owner.vanillaTagKeys.getOrPut(identifier) {
            val key = TagKey.create(registryKey, ResourceLocation.withDefaultNamespace(name))
            val obj = TagObject(key, mutableListOf(), mutableListOf(), mutableListOf(), mutableListOf())
            owner.data.vanillaTags += obj
            key to obj
        }
        val obj = key.second as TagObject<T>
        obj.entries.addAll(entries)
        obj.tagEntries.addAll(tagEntries)
        obj.optionalEntries.addAll(optionalEntries)
        obj.keyEntries.addAll(keyEntries)
        return key.first as TagKey<T>
    }

    /**
     * Configure the builder in a nice DSL-like block, and call [register] afterward.
     */
    fun configure(block: VanillaTagBuilder<T>.() -> Unit) = block(this).run { register() }

    /**
     * Configure the builder in a nice DSL-like block, and call [register] afterward.
     */
    fun configure(block: InstanceConsumer<VanillaTagBuilder<T>>) = configure { gluedApply(block) }
}

class BuiltInTagBuilder<T>(
    val owner: BrokenReg,
    val registryKey: ResourceKey<out Registry<T>>,
    val name: String
) {
    /**
     * Whether to replace all contents (if any) in the tag.
     */
    @JvmField
    var replace = false

    /**
     * A list of objects to add to the tag.
     */
    private val entries = mutableListOf<Holder<T>>()

    /**
     * A list of optional [ResourceLocation] to add to the tag.
     */
    private val optionalEntries = mutableListOf<ResourceLocation>()

    /**
     * A list of tags to add to the tag. Effectively this will recursively add all of their contents to this tag.
     * This is vanilla behavior (try placing a '#' in front of an ID in a tag file).
     */
    private val tagEntries = mutableListOf<TagKey<T>>()

    /**
     * A list of [ResourceKey]s to add to the tag. Used for registries (like biomes) where only a [ResourceKey]
     * is available and a real registered instance can't be resolved at datagen time.
     */
    private val keyEntries = mutableListOf<ResourceKey<T>>()

    /**
     * Lazily resolves the actual [Registry] instance backing [registryKey], for registries that are
     * built-in and thus have real instances available (e.g. entity types, blocks, items).
     * Returns `null` for dynamic/datapack registries (e.g. biomes) that have no static instance.
     */
    @Suppress("UNCHECKED_CAST")
    private fun resolveRegistry(): Registry<T>? = BuiltInRegistries.REGISTRY.get(registryKey.location()) as? Registry<T>

    // Various methods for adding entries :)
    fun add(vararg entries: Holder<T>) = apply { this.entries.addAll(entries) }
    fun add(vararg tags: TagKey<T>) = apply { this.tagEntries.addAll(tags) }
    fun add(vararg keys: ResourceKey<T>) = apply { this.keyEntries.addAll(keys) }
    fun add(vararg entries: T & Any) = apply {
        val registry = resolveRegistry() ?: return@apply
        this.entries.addAll(entries.mapNotNull {
            registry.getResourceKey(it).map { key -> Holder.Reference.createStandAlone(registry.holderOwner(), key) }
                .getOrNull()
        })
    }

    fun addOptional(vararg locations: ResourceLocation) = apply {
        optionalEntries.addAll(locations)
    }

    operator fun plusAssign(entry: T & Any): Unit = run { add(entry) }
    operator fun plusAssign(entry: Holder<T>): Unit = run { add(entry) }
    operator fun plusAssign(tagKey: TagKey<T>): Unit = run { add(tagKey) }
    operator fun plusAssign(key: ResourceKey<T>): Unit = run { add(key) }
    operator fun plusAssign(entry: Array<T & Any>): Unit = run { add(*entry) }
    operator fun plusAssign(entry: Array<Holder<T>>): Unit = run { add(*entry) }
    operator fun plusAssign(tagKey: Array<TagKey<T>>): Unit = run { add(*tagKey) }
    operator fun plusAssign(keys: Array<ResourceKey<T>>): Unit = run { add(*keys) }

    /**
     * Register the tag to the [BrokenReg] instance and return a [TagKey].
     */
    @Suppress("UNCHECKED_CAST")
    fun register(): TagKey<T> {
        val identifier = "${registryKey.location()}:${owner.modId}:$name"
        val key = owner.builtInTagKeys.getOrPut(identifier) {
            val key = TagKey.create(registryKey, ResourceLocation.withDefaultNamespace(name))
            val obj = TagObject(key, mutableListOf(), mutableListOf(), mutableListOf(), mutableListOf())
            owner.data.builtInTags += obj
            key to obj
        }
        val obj = key.second as TagObject<T>
        obj.entries.addAll(entries)
        obj.tagEntries.addAll(tagEntries)
        obj.optionalEntries.addAll(optionalEntries)
        obj.keyEntries.addAll(keyEntries)
        return key.first as TagKey<T>
    }

    /**
     * Configure the builder in a nice DSL-like block, and call [register] afterward.
     */
    fun configure(block: BuiltInTagBuilder<T>.() -> Unit) = block(this).run { register() }

    /**
     * Configure the builder in a nice DSL-like block, and call [register] afterward.
     */
    fun configure(block: InstanceConsumer<BuiltInTagBuilder<T>>) = configure { gluedApply(block) }
}

open class NamespacedTagBuilder<T>(
    private val owner: BrokenReg,
    private val registryKey: ResourceKey<out Registry<T>>,
    private val location: String,
    private val name: String
) {
    /**
     * Whether to replace all contents (if any) in the tag.
     */
    @JvmField
    var replace = false

    /**
     * A list of objects to add to the tag.
     */
    protected val entries = mutableListOf<Holder<T>>()

    /**
     * A list of optional [ResourceLocation] to add to the tag.
     */
    protected val optionalEntries = mutableListOf<ResourceLocation>()

    /**
     * A list of tags to add to the tag. Effectively this will recursively add all of their contents to this tag.
     * This is vanilla behavior (try placing a '#' in front of an ID in a tag file).
     */
    protected val tagEntries = mutableListOf<TagKey<T>>()

    /**
     * A list of [ResourceKey]s to add to the tag. Used for registries (like biomes) where only a [ResourceKey]
     * is available and a real registered instance can't be resolved at datagen time.
     */
    protected val keyEntries = mutableListOf<ResourceKey<T>>()

    /**
     * Lazily resolves the actual [Registry] instance backing [registryKey], for registries that are
     * built-in and thus have real instances available (e.g. entity types, blocks, items).
     * Returns `null` for dynamic/datapack registries (e.g. biomes) that have no static instance.
     */
    @Suppress("UNCHECKED_CAST")
    private fun resolveRegistry(): Registry<T>? = BuiltInRegistries.REGISTRY.get(registryKey.location()) as? Registry<T>

    // Various methods for adding entries :)
    open fun add(vararg entries: Holder<T>) = apply { this.entries.addAll(entries) }
    open fun add(vararg tags: TagKey<T>) = apply { this.tagEntries.addAll(tags) }
    open fun add(vararg keys: ResourceKey<T>) = apply { this.keyEntries.addAll(keys) }
    open fun add(vararg entries: T & Any) = apply {
        val registry = resolveRegistry() ?: return@apply
        this.entries.addAll(entries.mapNotNull {
            registry.getResourceKey(it).map { key -> Holder.Reference.createStandAlone(registry.holderOwner(), key) }
                .getOrNull()
        })
    }

    open fun addOptional(vararg locations: ResourceLocation) = apply {
        optionalEntries.addAll(locations)
    }

    operator fun plusAssign(entry: T & Any): Unit = run { add(entry) }
    operator fun plusAssign(entry: Holder<T>): Unit = run { add(entry) }
    operator fun plusAssign(tagKey: TagKey<T>): Unit = run { add(tagKey) }
    operator fun plusAssign(key: ResourceKey<T>): Unit = run { add(key) }
    operator fun plusAssign(entry: Array<T & Any>): Unit = run { add(*entry) }
    operator fun plusAssign(entry: Array<Holder<T>>): Unit = run { add(*entry) }
    operator fun plusAssign(tagKey: Array<TagKey<T>>): Unit = run { add(*tagKey) }
    operator fun plusAssign(keys: Array<ResourceKey<T>>): Unit = run { add(*keys) }

    /**
     * Register the tag to the [BrokenReg] instance and return a [TagKey].
     */
    open fun register(): TagKey<T> = TagKey.create(registryKey, ResourceLocation.fromNamespaceAndPath(location, name)).also {
        owner.data.tags += TagObject(it, entries, tagEntries, optionalEntries, keyEntries)
    }

    /**
     * Configure the builder in a nice DSL-like block, and call [register] afterward.
     */
    open fun configure(block: NamespacedTagBuilder<T>.() -> Unit) = block(this).run { register() }

    /**
     * Configure the builder in a nice DSL-like block, and call [register] afterward.
     */
    fun configure(block: InstanceConsumer<NamespacedTagBuilder<T>>) = configure { gluedApply(block) }
}