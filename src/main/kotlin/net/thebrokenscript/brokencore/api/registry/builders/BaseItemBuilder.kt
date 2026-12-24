package net.thebrokenscript.brokencore.api.registry.builders

import compat.net.neoforged.neoforge.client.model.generators.ItemModelProvider
import net.minecraft.client.color.item.ItemColor
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.Item
import net.minecraft.world.item.Item.Properties
import net.thebrokenscript.brokencore.api.dsl.chain
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.builders.item.RecipeBuilder
import net.thebrokenscript.brokencore.api.registry.dsl.RegistryDslMarker
import net.thebrokenscript.brokencore.api.registry.handlers.ItemHandler
import net.thebrokenscript.brokencore.api.registry.objects.ItemEntry
import net.thebrokenscript.brokencore.api.util.InstanceConsumer
import net.thebrokenscript.brokencore.api.util.LangUtil

@RegistryDslMarker
abstract class BaseItemBuilder<T : Item, M : ItemModelProvider, S : BaseItemBuilder<T, M, S>>(
    parent: BrokenReg, name: String,

    /**
     * The item constructor.
     */
    var ctor: (Properties) -> T
) : AbstractBuilder<S, Item, T, ItemEntry<T>>(parent, Registries.ITEM, name) {
    /**
     * The [Properties] for this item.
     */
    private var props: () -> Properties = { Properties() }

    /**
     * The [CreativeModeTab]s this item should be registered to.
     */
    private var creativeTabs = mutableListOf<ResourceKey<CreativeModeTab>>()
    private var disableCreativeTab = false

    /**
     * An optional [ItemColor] handler for this item.
     */
    @JvmField
    var colorHandler: (() -> ItemColor)? = null

    /**
     * The localized name of the item, in the English (US) language file, or `en_us`.
     */
    @JvmField
    var lang: String? = LangUtil.getAutomaticName(id)

    /**
     * Set the initial [Properties] of the item, and optionally configure them with a [block].
     */
    @JvmOverloads
    fun props(props: Properties, block: InstanceConsumer<Properties> = InstanceConsumer {}) = props({ props }, block)

    /**
     * Set the initial [Properties] of the item, and optionally configure them with a [block].
     */
    @JvmOverloads
    fun props(props: () -> Properties, block: InstanceConsumer<Properties> = InstanceConsumer {}) =
        apply { this.props = props.chain(block) }

    /**
     * Modify the [Properties] of the item with a configuration [block].
     */
    fun props(block: InstanceConsumer<Properties>) = apply { props = props.chain(block) }

    /**
     * Set the model for this item with a [builder].
     */
    abstract fun model(builder: InstanceConsumer<M>): S

    /**
     * Add a creative tab this item should be registered to.
     */
    fun tab(tab: ResourceKey<CreativeModeTab>) = apply { creativeTabs += tab }

    /**
     * Explicitly force the data generator to not generate a language key for this item.
     */
    fun noLang() = apply { lang = null }

    /**
     * Explicity force no tab for an item
     */
    fun noTab() = apply {
        creativeTabs.clear()
        disableCreativeTab = true
    }

    /**
     * The tags for this item.
     */
    private var tagBuilder: InstanceConsumer<ItemTagsBuilder<T>>? = null

    /**
     * Set the tags for this item with a [builder].
     */
    fun tags(builder: InstanceConsumer<ItemTagsBuilder<T>>) = apply {
        tagBuilder = builder
    }

    /**
     * Add a recipe for the item.
     */
    @Suppress("UNCHECKED_CAST")
    fun recipe(block: RecipeBuilder<T, M, S>.() -> Unit) = apply { RecipeBuilder(this as S).apply(block).register() }

    override fun createEntry(key: ResourceKey<Item>): ItemEntry<T> = ItemEntry(key)

    @Suppress("UNCHECKED_CAST")
    override fun onRegistered(entry: ItemEntry<T>) {
        colorHandler?.let { ItemHandler.colorHandlers[entry] = it }

        if (creativeTabs.isEmpty() && !disableCreativeTab) {
            parent.creativeTab?.let { creativeTabs += it }
        }

        for (tab in creativeTabs) {
            parent.creativeTabs.computeIfAbsent(tab) { mutableListOf() }.add(key)
        }

        tagBuilder?.let {
            parent.vanillaItemTags[entry as ItemEntry<Item>] =
                it as InstanceConsumer<ItemTagsBuilder<Item>>
        }
    }

    override fun createObject(): T = ctor(props())

    override fun register(): ItemEntry<T> = super.register().also {
        lang?.let { parent.data.lang["item.${parent.modId}.$name"] = it }
    }
}
