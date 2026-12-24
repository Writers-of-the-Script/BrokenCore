package net.thebrokenscript.brokencore.api.registry.builders

import com.mojang.serialization.JsonOps
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.core.Holder
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.level.Level
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.storage.loot.LootTable
import net.thebrokenscript.brokencore.api.brain.util.BuiltBrain
import net.thebrokenscript.brokencore.api.dsl.chain
import net.thebrokenscript.brokencore.api.dsl.chain2
import net.thebrokenscript.brokencore.api.dsl.encodeOrThrow
import net.thebrokenscript.brokencore.api.entity.SpawnConditions
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.biome_spawns.IBiomeSpawns
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.registry.handlers.ClientEntityHandler
import net.thebrokenscript.brokencore.api.registry.handlers.EntityHandler
import net.thebrokenscript.brokencore.api.registry.objects.EntityAttributeDefaults
import net.thebrokenscript.brokencore.api.registry.objects.EntityEntry
import net.thebrokenscript.brokencore.api.util.InstanceConsumer
import net.thebrokenscript.brokencore.api.util.LangUtil
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.impl.registry.BCTags

/**
 * A builder for an entity.
 */
@RegistryDslMarker
open class EntityBuilder<T : Entity>(
    parent: BrokenReg, name: String, private val ctor: (EntityType<T>, Level) -> T
) : AbstractBuilder<EntityBuilder<T>, EntityType<*>, EntityType<T>, EntityEntry<T>>(
    parent, Registries.ENTITY_TYPE, name
) {
    /**
     * Spawn Data for Biome Modifiers
     */
    private data class SpawnData(
        val tag: TagKey<Biome>?,
        val biome: ResourceKey<Biome>?,
        val weight: Int,
        val min: Int,
        val max: Int
    )

    private val biomeSpawnData = mutableListOf<SpawnData>()

    /**
     * A register callback for the client-side.
     * This is done to fix some fuckery because of @[net.neoforged.api.distmarker.OnlyIn].
     */
    private var clientRegisterCallback: (EntityEntry<T>) -> Unit = {}

    /**
     * The [AttributeSupplier.Builder] for this entity.
     */
    private var attrs: () -> AttributeSupplier.Builder = { AttributeSupplier.Builder() }

    /**
     * The property builder for this entity.
     */
    private var props: () -> EntityType.Builder<T> = { EntityType.Builder.of(ctor, category) }

    /**
     * The [MobCategory] classification of this entity.
     */
    @JvmField
    var category: MobCategory = MobCategory.MISC

    /**
     * The localized name of the entity, in the English (US) language file, or `en_us`.
     */
    @JvmField
    var lang: String? = LangUtil.getAutomaticName(id)

    /**
     * The loot table builder.
     */
    @JvmField
    var loot: (LootTable.Builder.(EntityEntry<*>) -> Unit)? = null

    /**
     * The [EntityRendererProvider] for this entity. If it is `null`, then no renderer will be registered.
     */
    var renderer: (() -> (EntityRendererProvider.Context) -> EntityRenderer<in T>)?
        get() = null
        set(value) {
            PlatformUtil.runWhenOn(Side.CLIENT) {
                {
                    clientRegisterCallback = if (value != null) {
                        {
                            ClientEntityHandler.add(ClientEntityHandler.EntityRendererInfo(it) {
                                EntityRendererProvider<T> { cx ->
                                    @Suppress("UNCHECKED_CAST")
                                    value()(cx) as EntityRenderer<T>
                                }
                            })
                        }
                    } else {
                        {}
                    }
                }
            }
        }

    /**
     * The [SpawnConditions] getter for this entity. If it is `null`, then no spawn conditions will be registered.
     */
    @JvmField
    var spawns: Holder<SpawnConditions>? = null

    /**
     * Set the initial [AttributeSupplier.Builder] for the entity, and optionally configure it with a [block].
     */
    @JvmOverloads
    fun attrs(
        attrs: AttributeSupplier.Builder, block: InstanceConsumer<AttributeSupplier.Builder> = InstanceConsumer {}
    ) = attrs({ attrs }, block)

    /**
     * Set the initial [AttributeSupplier.Builder] for the entity, and optionally configure it with a [block].
     */
    @JvmOverloads
    fun attrs(
        attrs: () -> AttributeSupplier.Builder, block: InstanceConsumer<AttributeSupplier.Builder> = InstanceConsumer {}
    ) = apply {
        this.attrs = attrs.chain(block)
        EntityAttributeDefaults.put(id) { this.attrs().build() }
    }

    /**
     * Modify the [AttributeSupplier.Builder] for the entity with a configuration [block].
     */
    fun attrs(block: InstanceConsumer<AttributeSupplier.Builder>) = apply { attrs = attrs.chain(block) }

    /**
     * Modify the properties of the entity with a configuration [block].
     */
    fun props(block: InstanceConsumer<EntityType.Builder<T>>) = apply { props = props.chain(block) }

    /**
     * Adds Biome Modifier to Entity, applies to a biome tag.
     */
    fun biomeSpawn(
        biomeTag: TagKey<Biome>,
        weight: Int,
        minCount: Int,
        maxCount: Int
    ) = apply {
        biomeSpawnData.add(
            SpawnData(biomeTag, null, weight, minCount, maxCount)
        )
    }

    /**
     * Adds Biome Modifier to Entity, applies to a single biome.
     */
    fun biomeSpawn(
        biome: ResourceKey<Biome>,
        weight: Int,
        minCount: Int,
        maxCount: Int
    ) = apply {
        biomeSpawnData.add(
            SpawnData(null, biome, weight, minCount, maxCount)
        )
    }

    /**
     * Adds Biome Modifier to Entity, applies to ANY biome.
     */
    fun biomeSpawn(
        weight: Int,
        minCount: Int,
        maxCount: Int
    ) = biomeSpawn(BCTags.ANY_BIOME, weight, minCount, maxCount)

    fun <E: LivingEntity> brain(builtBrain: BuiltBrain<E>) {
        if (!PlatformUtil.isDataGen()) builtBrain.register()
    }

    /**
     * Explicitly force the data generator to not generate a language key for this entity.
     */
    fun noLang() = apply { lang = null }

    fun loot(builder: LootTable.Builder.(EntityEntry<*>) -> Unit) = apply {
        loot = (loot ?: { _, _ -> }).chain2(builder)
    }

    override fun onRegistered(entry: EntityEntry<T>) {
        PlatformUtil.runWhenOn(Side.CLIENT) { { clientRegisterCallback(entry) } }

        spawns?.let { EntityHandler.spawns[entry] = it::value }
        attrs.let { EntityHandler.attrs[entry] = it }

        biomeSpawnData.forEach { data ->
            parent.biomeSpawns.add(object : IBiomeSpawns {
                override val spawnBiomeTag = data.tag
                override val spawnBiome = data.biome
                override val spawnWeight = data.weight
                override val spawnMinCount = data.min
                override val spawnMaxCount = data.max

                override fun entityType() = entry.get()
            })
        }
    }

    override fun createObject(): EntityType<T> = props().build(name)
    override fun createEntry(key: ResourceKey<EntityType<*>>): EntityEntry<T> = EntityEntry(key)

    override fun register(): EntityEntry<T> = super.register().also { entity ->
        lang?.let { parent.data.lang["entity.${parent.modId}.$name"] = it }

        loot?.let {
            parent.data.lootTables.register {
                val base = LootTable.lootTable().setRandomSequence(id)

                base.it(entity)

                val json = LootTable.DIRECT_CODEC.encodeOrThrow(
                    parent.registries.createSerializationContext(JsonOps.INSTANCE),
                    base.build()
                ).asJsonObject

                json.addProperty("type", "minecraft:entity")
                val item = "data/${id.namespace}/loot_table/entities/${id.path}.json" to json

                parent.data.lootTables += arrayOf(item)
            }
        }
    }
}