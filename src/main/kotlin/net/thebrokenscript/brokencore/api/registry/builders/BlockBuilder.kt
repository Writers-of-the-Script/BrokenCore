package net.thebrokenscript.brokencore.api.registry.builders

import com.mojang.serialization.JsonOps
import net.minecraft.advancements.critereon.StatePropertiesPredicate
import net.minecraft.client.color.block.BlockColor
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.SlabBlock
import net.minecraft.world.level.block.state.BlockBehaviour.Properties
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.level.block.state.properties.SlabType
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.thebrokenscript.brokencore.api.datagen.providers.BCBlockStateProvider
import net.thebrokenscript.brokencore.api.dsl.chain
import net.thebrokenscript.brokencore.api.dsl.chain3
import net.thebrokenscript.brokencore.api.dsl.encodeOrThrow
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.registry.handlers.ClientBlockHandler
import net.thebrokenscript.brokencore.api.registry.objects.BlockEntry
import net.thebrokenscript.brokencore.api.registry.objects.ItemEntry
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry
import net.thebrokenscript.brokencore.api.registry.util.condition
import net.thebrokenscript.brokencore.api.registry.util.entry
import net.thebrokenscript.brokencore.api.registry.util.pool
import net.thebrokenscript.brokencore.api.registry.util.rolls
import net.thebrokenscript.brokencore.api.util.InstanceConsumer
import net.thebrokenscript.brokencore.api.util.LangUtil

/**
 * A builder for a [Block], or an object of type [T] which extends [Block].
 *
 * @param parent The parent [BrokenReg] instance.
 * @param name The registry name/ID of the block.
 * @param ctor The constructor of the block.
 */
@RegistryDslMarker
open class BlockBuilder<T : Block>(parent: BrokenReg, name: String, private val ctor: (Properties) -> T) :
    AbstractBuilder<BlockBuilder<T>, Block, T, BlockEntry<T>>(
        parent, Registries.BLOCK, name
    ) {
    /**
     * The [Properties] for this block.
     */
    private var props: () -> Properties = { Properties.of() }

    /**
     * If this should register an item, this is its [BlockItemBuilder], which will be registered after this.
     */
    private var itemBuilder: BlockItemBuilder<T>? = null

    /**
     * The tags for this block.
     */
    private var tagBuilder: InstanceConsumer<BlockTagsBuilder<T>>? = null

    /**
     * An optional [BlockColor] handler for this block.
     */
    @JvmField
    var colorHandler: (() -> BlockColor)? = null

    /**
     * The localized name of the block, in the English (US) language file, or `en_us`.
     */
    @JvmField
    var lang: String? = LangUtil.getAutomaticName(id)

    /**
     * The loot table builder.
     */
    @JvmField
    var loot: (LootTable.Builder.(ItemEntry<*>, BlockEntry<*>) -> Unit)? = null

    /**
     * Set the initial [Properties] of the block, and optionally configure them with a [block].
     */
    @JvmOverloads
    fun props(props: Properties, block: InstanceConsumer<Properties> = InstanceConsumer {}) = props({ props }, block)

    /**
     * Set the initial [Properties] of the block, and optionally configure them with a [block].
     */
    @JvmOverloads
    fun props(props: () -> Properties, block: InstanceConsumer<Properties> = InstanceConsumer {}) =
        apply { this.props = props.chain(block) }

    /**
     * Modify the [Properties] of the block with a configuration [block].
     */
    fun props(block: InstanceConsumer<Properties>) = apply { props = props.chain(block) }

    /**
     * Set the tags for this block with a [builder].
     */
    fun tags(builder: InstanceConsumer<BlockTagsBuilder<T>>) = apply {
        tagBuilder = builder
    }


    /**
     * Set the model for this block with a [builder].
     */
    fun model(builder: InstanceConsumer<BCBlockStateProvider<T>>) = apply {
        parent.data.blockModels.register {
            BCBlockStateProvider<T>(it, parent, id).gluedApply(builder).registerStatesAndModels()
        }
    }

    /**
     * Create a [BlockItem] for this [Block], and give it some optional custom configuration.
     */
    @JvmOverloads
    fun item(builder: InstanceConsumer<BlockItemBuilder<T>> = InstanceConsumer {}) = apply {
        itemBuilder = BlockItemBuilder<T>(parent, name).gluedApply(builder)
    }

    fun loot(builder: LootTable.Builder.(ItemEntry<*>, BlockEntry<*>) -> Unit) = apply {
        loot = (loot ?: { _, _ -> }).chain3(builder)
    }

    fun noLoot() = loot { _, _ -> }

    fun simpleLoot() = loot { item, _ ->
        pool {
            rolls = 1f

            condition(ExplosionCondition.survivesExplosion())
            entry(LootItem.lootTableItem(item.get()))
        }
    }

    fun simpleLoot(item: () -> ItemLike) = loot { _, _ ->
        pool {
            rolls = 1f

            condition(ExplosionCondition.survivesExplosion())
            entry(LootItem.lootTableItem(item()))
        }
    }

    fun doorLoot() = loot { item, block ->
        pool {
            rolls = 1f

            condition(ExplosionCondition.survivesExplosion())

            entry(
                LootItem.lootTableItem(item.get()).`when`(
                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(block.get()).setProperties(
                        StatePropertiesPredicate.Builder.properties().hasProperty(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                    )
                )
            )
        }
    }

    fun doorLoot(item: () -> ItemLike) = loot { _, block ->
        pool {
            rolls = 1f

            condition(ExplosionCondition.survivesExplosion())

            entry(
                LootItem.lootTableItem(item()).`when`(
                    LootItemBlockStatePropertyCondition.hasBlockStateProperties(block.get()).setProperties(
                        StatePropertiesPredicate.Builder.properties().hasProperty(DoorBlock.HALF, DoubleBlockHalf.LOWER)
                    )
                )
            )
        }
    }

    fun slabLoot() = loot { item, block ->
        pool {
            rolls = 1f

            entry(
                LootItem.lootTableItem(item.get()).apply(
                    SetItemCountFunction.setCount(ConstantValue.exactly(2f)).`when`(
                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(block.get()).setProperties(
                            StatePropertiesPredicate.Builder.properties().hasProperty(SlabBlock.TYPE, SlabType.DOUBLE)
                        )
                    )
                ).apply(ApplyExplosionDecay.explosionDecay())
            )
        }
    }

    fun simpleItem(tab: RegistryEntry<CreativeModeTab, CreativeModeTab>? = null) = item {
        lang = this@BlockBuilder.lang
        tab?.let { tab(it.key) }
        model {
            simple()
        }
    }


    fun simpleFenceItem(texture: String, tab: RegistryEntry<CreativeModeTab, CreativeModeTab>? = null) = item {
        lang = this@BlockBuilder.lang
        tab?.let { tab(it.key) }
        model {
            fenceInventory(texture = ResourceLocation.fromNamespaceAndPath(id.namespace, "block/$texture"))
        }
    }

    fun simpleWallItem(texture: String, tab: RegistryEntry<CreativeModeTab, CreativeModeTab>? = null) = item {
        lang = this@BlockBuilder.lang
        tab?.let { tab(it.key) }
        model {
            wallInventory(wall = ResourceLocation.fromNamespaceAndPath(id.namespace, "block/$texture"))
        }
    }


    fun simpleItemNoTab() = item {
        lang = this@BlockBuilder.lang

        noTab()

        model {
            simple()
        }
    }

    /**
     * Explicitly force the data generator to not generate a language key for this block.
     */
    fun noLang() = apply { lang = null }

    @Suppress("UNCHECKED_CAST")
    override fun onRegistered(entry: BlockEntry<T>) {
        colorHandler?.let { ClientBlockHandler.addColorHandler(entry, it) }
        tagBuilder?.let {
            parent.vanillaBlockTags[entry as BlockEntry<Block>] =
                it as InstanceConsumer<BlockTagsBuilder<Block>>
        }
    }

    override fun createObject(): T = ctor(props.invoke())
    override fun createEntry(key: ResourceKey<Block>): BlockEntry<T> = BlockEntry(key, itemBuilder?.key)

    override fun register(): BlockEntry<T> = super.register().also { block ->
        lang?.let { parent.data.lang["block.${id.namespace}.${id.path}"] = it }

        itemBuilder?.register()?.let { item ->
            loot?.let {
                parent.data.lootTables.register {
                    val base = LootTable.lootTable().setRandomSequence(id)

                    base.it(item, block)

                    val json = LootTable.DIRECT_CODEC.encodeOrThrow(
                        parent.registries.createSerializationContext(JsonOps.INSTANCE),
                        base.build()
                    ).asJsonObject

                    json.addProperty("type", "minecraft:block")
                    val item = "data/${id.namespace}/loot_table/blocks/${id.path}.json" to json

                    parent.data.lootTables += arrayOf(item)
                }
            }
        }
    }
}
