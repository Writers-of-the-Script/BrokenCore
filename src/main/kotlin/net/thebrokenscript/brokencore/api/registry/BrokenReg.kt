package net.thebrokenscript.brokencore.api.registry

import com.google.common.collect.ImmutableMap
import com.google.gson.JsonObject
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.HolderLookup
import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.data.DataProvider
import net.minecraft.data.PackOutput
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.sounds.SoundEvent
import net.minecraft.tags.TagKey
import net.minecraft.world.damagesource.DamageType
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.*
import net.minecraft.world.item.armortrim.TrimMaterial
import net.minecraft.world.item.armortrim.TrimPattern
import net.minecraft.world.level.Level
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.WoodType
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType
import net.minecraft.world.level.material.Fluid
import net.shadowmaster435.parsinator.Parsinator
import net.shadowmaster435.parsinator.dsl.ParsinatorBuilder
import net.shadowmaster435.parsinator.util.ParsinatorParserOutput
import net.thebrokenscript.brokencore.api.animation.gecko.AnimationTreeEnum
import net.thebrokenscript.brokencore.api.animation.gecko.EntityAnimationTreePacket
import net.thebrokenscript.brokencore.api.util.annotation.UnfinishedApi
import net.thebrokenscript.brokencore.api.client.cinematic.ChaseCamera
import net.thebrokenscript.brokencore.api.client.cinematic.CinematicCamera
import net.thebrokenscript.brokencore.api.client.cinematic.profile.CameraProfile
import net.thebrokenscript.brokencore.api.client.cinematic.profile.ChaseProfile
import net.thebrokenscript.brokencore.api.client.shader.injector.CoreShaderInjector
import net.thebrokenscript.brokencore.api.client.shader.injector.ShaderInjectorBase
import net.thebrokenscript.brokencore.api.client.shader.injector.ShaderInjectors
import net.thebrokenscript.brokencore.api.client.shader.injector.ShaderType
import net.thebrokenscript.brokencore.api.data.*
import net.thebrokenscript.brokencore.api.dsl.gluedApply
import net.thebrokenscript.brokencore.api.dsl.isServer
import net.thebrokenscript.brokencore.api.entity.SpawnConditions
import net.thebrokenscript.brokencore.api.entity.anim.TreeGeoEntity
import net.thebrokenscript.brokencore.api.event.RandomEvent
import net.thebrokenscript.brokencore.api.event.StoryEvent
import net.thebrokenscript.brokencore.api.fluids.FluidInfo
import net.thebrokenscript.brokencore.api.fluids.FluidSoundAction
import net.thebrokenscript.brokencore.api.platform.PlatformAttachments
import net.thebrokenscript.brokencore.api.platform.PlatformNetworking
import net.thebrokenscript.brokencore.api.platform.PlatformRegistries
import net.thebrokenscript.brokencore.api.registry.biome_spawns.IBiomeSpawns
import net.thebrokenscript.brokencore.api.registry.builders.*
import net.thebrokenscript.brokencore.api.registry.builders.interfaces.MenuConstructor
import net.thebrokenscript.brokencore.api.registry.datagen.*
import net.thebrokenscript.brokencore.api.registry.handlers.ClientEntityHandler
import net.thebrokenscript.brokencore.api.registry.objects.*
import net.thebrokenscript.brokencore.api.registry.preset.BlockPreset
import net.thebrokenscript.brokencore.api.registry.util.BuiltInTagBuilder
import net.thebrokenscript.brokencore.api.registry.util.NamespacedTagBuilder
import net.thebrokenscript.brokencore.api.registry.util.TagBuilder
import net.thebrokenscript.brokencore.api.registry.util.VanillaTagBuilder
import net.thebrokenscript.brokencore.api.responses.ChatResponse
import net.thebrokenscript.brokencore.api.responses.ChatResponseCondition
import net.thebrokenscript.brokencore.api.structure_nodes.abst.AbstractStructureNode
import net.thebrokenscript.brokencore.api.structure_nodes.registry.StructureNodeType
import net.thebrokenscript.brokencore.api.util.InstanceConsumer
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.api.util.data.ByteArrayConverter
import net.thebrokenscript.brokencore.impl.mixin.features.brain.SensorTypeInvoker
import net.thebrokenscript.brokencore.impl.registry.BCChatResponseActions
import net.thebrokenscript.brokencore.impl.registry.BCChatResponseConditions
import net.thebrokenscript.brokencore.impl.registry.RegistrationHandler
import org.jetbrains.annotations.ApiStatus
import java.util.*
import java.util.concurrent.CompletableFuture
import java.util.function.Supplier
import kotlin.enums.enumEntries

/**
 * A registrate-like system for easily building and registering objects.
 */
open class BrokenReg(val modId: String) {
    @JvmSynthetic
    internal val vanillaTagKeys = linkedMapOf<String, Pair<TagKey<*>, TagObject<*>>>()

    @JvmSynthetic
    internal val builtInTagKeys = linkedMapOf<String, Pair<TagKey<*>, TagObject<*>>>()

    @JvmSynthetic
    internal val vanillaBlockTags = linkedMapOf<BlockEntry<Block>, InstanceConsumer<BlockTagsBuilder<Block>>>()

    @JvmSynthetic
    internal val vanillaItemTags = linkedMapOf<ItemEntry<Item>, InstanceConsumer<ItemTagsBuilder<Item>>>()

    /**
     * The registered fluids.
     */
    val fluids = linkedMapOf<ResourceLocation, RegistryEntry<Fluid, out Fluid>>()

    /**
     * The registered fluid info objects.
     */
    val fluidInfos = linkedMapOf<ResourceLocation, FluidInfo>()

    /**
     * The queue of objects to be registered.
     */
    private val registrationQueue = mutableListOf<BuiltObject<*, *, *>>()

    private var liveHandler: RegistrationHandler? = null

    /**
     * A map of creative tabs to items that should be in them.
     */
    val creativeTabs = mutableMapOf<ResourceKey<CreativeModeTab>, MutableList<ResourceKey<Item>>>()

    /**
     * The data manager for all things that need datagen.
     */
    val data = DataManager()

    lateinit var registries: HolderLookup.Provider

    /**
     * Any [PreparableReloadListener]s that need to be registered.
     */
    val reloadListeners = mutableListOf<PreparableReloadListener>()

    /**
     * Any [IBiomeSpawns] that need to be registered.
     */
    val biomeSpawns = mutableListOf<IBiomeSpawns>()

    /**
     * TODO: docs
     */
    @JvmSynthetic
    internal val trimPatterns = mutableListOf<TrimPatternBuilder>()

    @JvmSynthetic
    internal val trimMaterials = mutableListOf<TrimMaterialBuilder>()

    /**
     * The current creative tab to register items to.
     * If this is `null`, then items won't be registered to a tab by default.
     */
    var creativeTab: ResourceKey<CreativeModeTab>? = null

    init {
        PlatformRegistries.INSTANCE.setup(this)
    }

    /**
     * Creates a [ResourceLocation] based on the [modId].
     */
    fun id(id: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(modId, id)

    /**
     * Accepts a [BuiltObject]: queues it for registration, or registers it
     * immediately if the platform has already drained this registrar.
     */
    fun <R, T : R, E : RegistryEntry<R, T>> accept(built: BuiltObject<R, T, E>): ResourceKey<R> {
        val handler = liveHandler
        if (handler != null) built.accept(handler) else registrationQueue.add(built)
        return built.key()
    }

    /**
     * Register an object to any registry in a deferred manner.
     */
    fun <R, T : R> generic(registry: ResourceKey<Registry<R>>, name: String, getter: () -> T) =
        RegistryEntry<R, T>(accept(BuiltObject(registry, id(name), getter, {}, ::RegistryEntry)))

    /**
     * Register an entry to a dynamic (datapack) registry at runtime, without JSON.
     * The factory runs on every registry load, so it must be pure and thread-safe.
     * Datapack entries with the same id take priority.
     */
    fun <T : Any> dynamic(
        registry: ResourceKey<out Registry<T>>,
        name: String,
        factory: (DynamicContext) -> T
    ): DynamicEntry<T> {
        val key = ResourceKey.create(registry, id(name))
        DynamicRegistryInjector.add(key, factory)
        return DynamicEntry(key)
    }

    /**
     * Creates a new [DimensionTypeBuilder], executes the [config] block, and registers it at runtime.
     */
    fun dimensionType(name: String, config: InstanceConsumer<DimensionTypeBuilder> = InstanceConsumer {}) =
        DimensionTypeBuilder(this, name).gluedApply(config).register()

    /**
     * Creates a new [DimensionBuilder], executes the [config] block, and registers it at runtime.
     * Returns the [Level] key used everywhere else (teleports, level checks, ...).
     */
    fun dimension(name: String, config: InstanceConsumer<DimensionBuilder>): ResourceKey<Level> =
        DimensionBuilder(this, name).gluedApply(config).register()

    /**
     * Creates a new [BiomeBuilder], executes the [config] block, and registers it at runtime.
     */
    fun biome(name: String, config: InstanceConsumer<BiomeBuilder>): DynamicEntry<Biome> =
        BiomeBuilder(this, name).gluedApply(config).register()

    fun woodType(woodType: WoodType) = PlatformRegistries.INSTANCE.registerWoodType(modId, woodType)
    fun blockSetType(blockSetType: BlockSetType) = PlatformRegistries.INSTANCE.registerBlockSetType(modId, blockSetType)

    /**
     * Creates a new block preset
     */
    fun <T : Block> blockPreset(
        ctor: (BlockBehaviour.Properties) -> T,
        config: BlockBuilder<T>.(registryName: String, extraParams: Array<out String>) -> Unit
    ) = BlockPreset(config, ctor)

    /**
     * Creates a new block preset
     */
    fun blockPreset(
        config: BlockBuilder<Block>.(registryName: String, extraParams: Array<out String>) -> Unit
    ) = BlockPreset(config, ::Block)

    /**
     * Creates a new block preset
     */
    fun <T : Block> blockPreset(
        ctor: (BlockBehaviour.Properties) -> T, config: BlockBuilder<T>.(registryName: String) -> Unit
    ) = BlockPreset({ registryName, _ -> config(registryName) }, ctor)

    /**
     * Creates a new block preset
     */
    fun blockPreset(
        config: BlockBuilder<Block>.(registryName: String) -> Unit
    ) = BlockPreset({ registryName, _ -> config(registryName) }, ::Block)

    /**
     * Executes the block defined in the preset,
     * and registers it via provided name.
     */
    fun block(
        name: String, preset: BlockPreset<*>, vararg params: String
    ) = preset.configure(name, this, params)

    /**
     * Executes the block defined in the preset, overriding the previous ctor
     * and registers it via provided name.
     */
    fun <T : Block> block(
        name: String, preset: BlockPreset<T>, ctor: (BlockBehaviour.Properties) -> T, vararg params: String
    ) = preset.configure(name, this, ctor, params)

    /**
     * Executes the block defined in the preset,
     * and registers it via provided name.
     */
    fun block(
        name: String, preset: BlockPreset<Block>, config: InstanceConsumer<BlockBuilder<Block>>, vararg params: String
    ) = preset.configure(name, this, config, params)

    /**
     * Executes the block defined in the preset, overriding the previous ctor
     * and registers it via provided name.
     */
    fun <T : Block> block(
        name: String,
        preset: BlockPreset<T>,
        ctor: (BlockBehaviour.Properties) -> T,
        config: InstanceConsumer<BlockBuilder<T>>,
        vararg params: String
    ) = preset.configure(name, this, config, ctor, params)

    /**
     * Creates a new [BlockBuilder] with this as the parent, executes the [config] block defined, and registers it.
     */
    fun <T : Block> block(
        name: String,
        ctor: (BlockBehaviour.Properties) -> T,
        config: InstanceConsumer<BlockBuilder<T>> = InstanceConsumer {}
    ) = BlockBuilder(this, name, ctor).configure(config)


    /**
     * Creates a new basic [BlockBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    @JvmName("defaultBlock")
    fun block(name: String, config: InstanceConsumer<BlockBuilder<Block>> = InstanceConsumer {}) =
        BlockBuilder(this, name, ::Block).configure(config)


    /**
     * Creates a new [ItemBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun <T : Item> item(
        name: String, ctor: (Item.Properties) -> T, config: InstanceConsumer<ItemBuilder<T>> = InstanceConsumer {}
    ) = ItemBuilder(this, name, ctor).configure(config)

    /**
     * Creates a new basic [ItemBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    @JvmName("defaultItem")
    fun item(name: String, config: InstanceConsumer<ItemBuilder<Item>> = InstanceConsumer {}) =
        ItemBuilder(this, name, ::Item).configure(config)

    fun <T : TieredItem> tieredItem(
        name: String,
        tier: Tier,
        ctor: (tier: Tier, props: Item.Properties) -> T,
        config: InstanceConsumer<ItemBuilder<T>> = InstanceConsumer {}
    ) = ItemBuilder(this, name) { ctor(tier, it) }.configure(config)

    fun <T : ArmorItem> armorItem(
        name: String,
        material: Holder<ArmorMaterial>,
        type: ArmorItem.Type,
        ctor: (material: Holder<ArmorMaterial>, type: ArmorItem.Type, props: Item.Properties) -> T,
        config: InstanceConsumer<ItemBuilder<T>> = InstanceConsumer {}
    ) = ItemBuilder(this, name) { ctor(material, type, it) }.configure(config)

    /**
     * Creates a new [BlockItemBuilder] for the specified block, with this as the parent, executes the [config] block, and registers it.
     */
    fun <B : Block> blockItem(block: String, config: InstanceConsumer<BlockItemBuilder<B>> = InstanceConsumer {}) =
        BlockItemBuilder<B>(this, block).configure(config)

    /**
     * Creates a new [BlockEntityBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun <T : BlockEntity> blockEntity(
        name: String,
        ctor: (BlockEntityType<T>, BlockPos, BlockState) -> T,
        config: InstanceConsumer<BlockEntityBuilder<T>> = InstanceConsumer {}
    ) = BlockEntityBuilder(this, name, ctor).configure(config)

    /**
     * Creates a new [EntityBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun <T : Entity> entity(
        name: String,
        ctor: (EntityType<T>, Level) -> T,
        config: InstanceConsumer<EntityBuilder<T>> = InstanceConsumer {}
    ) = EntityBuilder(this, name, ctor).configure(config)

    /**
     * Creates a new [AdvancementBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun advancement(name: String, config: InstanceConsumer<AdvancementBuilder> = InstanceConsumer {}) =
        AdvancementBuilder(this, name).configure(config)

    /**
     * Registers a new [RegistryEntry] of [StructureProcessorType] with this as the parent.
     */
    fun <T : StructureProcessor> structureProcessorEntry(
        name: String, codec: MapCodec<T>
    ): RegistryEntry<StructureProcessorType<*>, StructureProcessorType<T>> =
        generic(Registries.STRUCTURE_PROCESSOR, name) { StructureProcessorType { codec } }

    /**
     * Creates a new [ChatResponseBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun <T : ChatResponse> chatResponse(
        name: String, ctor: () -> T, config: InstanceConsumer<ChatResponseBuilder<T>> = InstanceConsumer {}
    ) = ChatResponseBuilder(this, name, ctor).configure(config)

    /**
     * Creates a new [EventBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun <T : RandomEvent> event(
        name: String, ctor: () -> T, config: InstanceConsumer<EventBuilder<T>> = InstanceConsumer {}
    ) = EventBuilder(this, name, ctor).configure(config)

    /**
     * Creates a new [EventBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun <T : StoryEvent> storyEvent(
        name: String, ctor: () -> T, config: InstanceConsumer<StoryEventBuilder<T>> = InstanceConsumer {}
    ) = StoryEventBuilder(this, name, ctor).configure(config)

    /**
     * Creates a new [TagBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun <T> tag(
        registryKey: ResourceKey<out Registry<T>>,
        name: String,
        config: InstanceConsumer<TagBuilder<T>> = InstanceConsumer {}
    ) = TagBuilder(this, registryKey, name).configure(config)

    /**
     * Creates a new [VanillaTagBuilder][net.thebrokenscript.brokencore.api.registry.util.VanillaTagBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun <T> vanillaTag(
        registryKey: ResourceKey<out Registry<T>>,
        name: String,
        config: InstanceConsumer<VanillaTagBuilder<T>> = InstanceConsumer {}
    ) = VanillaTagBuilder(this, registryKey, name).configure(config)

    /**
     * Creates a new [VanillaTagBuilder][net.thebrokenscript.brokencore.api.registry.util.VanillaTagBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun <T> builtInTag(
        registryKey: ResourceKey<out Registry<T>>,
        name: String,
        config: InstanceConsumer<BuiltInTagBuilder<T>> = InstanceConsumer {}
    ): TagKey<T> {
        val entry =
            BuiltInTagGenerator.validBuiltInTags[registryKey]
                ?: throw IllegalArgumentException("No built in tags for registry '${registryKey.location()}'")
        if (!entry.contains(name)) throw IllegalArgumentException("No built in tag called '$name' for registry '${registryKey.location()}'")

        return BuiltInTagBuilder(this, registryKey, name).configure(config)
    }

    /**
     * Creates a new [CustomTagBuilder][net.thebrokenscript.brokencore.api.registry.util.NamespacedTagBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun <T> namespacedTag(
        registryKey: ResourceKey<out Registry<T>>,
        location: String,
        name: String,
        config: InstanceConsumer<NamespacedTagBuilder<T>> = InstanceConsumer {}
    ) = NamespacedTagBuilder(this, registryKey, location, name).configure(config)

    /**
     * Creates a new [SoundBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun sound(name: String, config: InstanceConsumer<SoundBuilder> = InstanceConsumer {}) =
        SoundBuilder(this, id(name)).configure(config)

    /**
     * Registers a new [StructureNodeType] with this as the parent, executes the [config] block, and registers it.
     */
    @UnfinishedApi
    fun <T : AbstractStructureNode> structureNodeType(
        name: String, ctor: (nodePos: BlockPos, data: CompoundTag, level: Level) -> T
    ) = StructureNodeTypeBuilder(this, name, ctor).register()


    /**
     * Registers a new [ChatResponseCondition] with this as the parent.
     */
    fun chatResponseCondition(
        name: String, doc: String = "", func: ServerPlayer.(JsonObject) -> Boolean
    ) = ChatResponseConditionBuilder(this, name, doc, func).register().also {
        BCChatResponseConditions.locations.add(id(name))
    }

    /**
     * Registers a new [ChatResponseCondition] with this as the parent.
     */
    fun chatResponseAction(
        name: String, doc: String = "", func: ServerPlayer.(JsonObject) -> Unit
    ) = ChatResponseActionBuilder(this, name, doc, func).register().also {
        BCChatResponseActions.locations.add(id(name))
    }

    /**
     * Registers a new [CinematicCamera], takes in [ResourceKey] for dimension and [CameraProfile] for camera behaviour
     */
    fun cinematicCam(dim: ResourceKey<Level>, profile: CameraProfile) = CinematicCamera.register(dim, profile)

    /**
     * Registers a new [ChaseCamera], takes in [EntityType] for which entity it should connect to and [ChaseProfile] for camera behaviour
     */
    fun chaseCam(entityType: EntityType<*>, profile: ChaseProfile) = ChaseCamera.register({ entityType }, profile)

    /**
     * Registers a new [ChaseCamera], takes in [EntityEntry] for which entity it should connect to and [ChaseProfile] for camera behaviour
     */
    fun chaseCam(entityEntry: EntityEntry<*>, profile: ChaseProfile) = ChaseCamera.register(entityEntry, profile)

    /**
     * Creates a new [SoundBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun sound(name: ResourceLocation, config: InstanceConsumer<SoundBuilder> = InstanceConsumer {}) =
        SoundBuilder(this, name).configure(config)

    @Suppress("UNCHECKED_CAST")
    @JvmSynthetic
    inline fun <reified E, T> animationPacket(name: String): EntityAnimationTreePacket<E, T>
        where E : AnimationTreeEnum<E>, E : Enum<E>, T : TreeGeoEntity<E, T>, T: Entity  =
        PlatformNetworking.INSTANCE.registerPacket(EntityAnimationTreePacket(id(name)) { enumEntries<E>() })

    /**
     * Recipe functions
     * @param name is just the internally referenced name, call it whatever the output is tbh
     * @param result is the id of the output item
     */
    fun shapedRecipe(
        name: String,
        result: ResourceLocation,
        count: Int = 1,
        config: InstanceConsumer<ShapedRecipeBuilder> = InstanceConsumer {}
    ) = ShapedRecipeBuilder(this, name, result, count).configure(config)

    /**
     * Smelting Recipe functions
     * @param name is just the internally referenced name, call it whatever the output is tbh
     * @param input is the id of the input item
     * @param result is the id of the output item
     */
    fun smeltingRecipe(
        name: String,
        input: ResourceLocation,
        result: ResourceLocation,
        config: InstanceConsumer<SmeltingRecipeBuilder> = InstanceConsumer {}
    ) = SmeltingRecipeBuilder(this, name, input, result).configure(config)

    fun shapelessRecipe(
        name: String,
        result: ResourceLocation,
        count: Int = 1,
        config: InstanceConsumer<ShapelessRecipeBuilder> = InstanceConsumer {}
    ) = ShapelessRecipeBuilder(this, name, result, count).configure(config)

    /**
     * Creates a new [JukeboxSongBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun jukeboxSong(
        name: String,
        sound: SoundEvent,
        length: Number,
        config: InstanceConsumer<JukeboxSongBuilder> = InstanceConsumer {}
    ) = jukeboxSong(name, Holder.direct(sound), length, config)

    /**
     * Creates a new [JukeboxSongBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun jukeboxSong(
        name: String,
        sound: Holder<SoundEvent>,
        length: Number,
        config: InstanceConsumer<JukeboxSongBuilder> = InstanceConsumer {}
    ) = JukeboxSongBuilder(this, name, sound, length).configure(config)

    /**
     * something something docs
     */
    fun playerAnimation(
        name: String, config: InstanceConsumer<PlayerAnimationBuilder> = InstanceConsumer {}
    ): ResourceLocation = PlayerAnimationBuilder(this, name).configure(config)

    /**
     * Creates a new [MenuBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun <M : AbstractContainerMenu> menu(
        name: String, ctor: MenuConstructor<M>, config: InstanceConsumer<MenuBuilder<M>> = InstanceConsumer {}
    ) = MenuBuilder(this, name, ctor).configure(config)

    /**
     * Creates a new [CreativeTabBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun creativeTab(name: String, config: InstanceConsumer<CreativeTabBuilder> = InstanceConsumer {}) =
        CreativeTabBuilder(this, name).configure(config)

    /**
     * Creates a new [DamageTypeBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun damageType(
        name: String, config: InstanceConsumer<DamageTypeBuilder> = InstanceConsumer {}
    ): RegistryEntry<DamageType, DamageType> {
        val type = DamageTypeBuilder(this, name).configure(config)

        return type
    }

    /**
     * TODO: docs
     */
    fun trimPattern(
        name: String, config: InstanceConsumer<TrimPatternBuilder> = InstanceConsumer {}
    ): ResourceKey<TrimPattern> = TrimPatternBuilder(this, name).configure(config)

    /**
     * TODO: docs
     */
    fun trimMaterial(
        name: String, config: InstanceConsumer<TrimMaterialBuilder> = InstanceConsumer {}
    ): ResourceKey<TrimMaterial> = TrimMaterialBuilder(this, name).configure(config)

    /**
     * TODO: docs
     */
    fun <T : Fluid> fluid(name: String, ctor: () -> T): RegistryEntry<Fluid, T> {
        val res = generic(Registries.FLUID, name, ctor)
        fluids[id(name)] = res
        return res
    }

    /**
     * TODO: docs
     */
    fun fluidInfo(
        name: String, config: InstanceConsumer<FluidInfoBuilder<FluidInfo>> = InstanceConsumer {}
    ): FluidInfo {
        val info = FluidInfoBuilder(::FluidInfo).gluedApply(config).build()

        fluidInfos[id(name)] = info

        return info
    }

    /**
     * TODO: docs
     */
    fun <I : FluidInfo> fluidInfo(
        name: String, ctor: (
            sounds: ImmutableMap<FluidSoundAction, SoundEvent>, canConvertToSource: Boolean, stillTexture: ResourceLocation?, flowingTexture: ResourceLocation?, overlayTexture: ResourceLocation?
        ) -> I, config: InstanceConsumer<FluidInfoBuilder<I>> = InstanceConsumer {}
    ): I {
        val info = FluidInfoBuilder(ctor).gluedApply(config).build()

        fluidInfos[id(name)] = info

        return info
    }

    /**
     * Creates a new [SimpleParticleBuilder] with this as the parent, executes the [config] block, and registers it.
     */
    fun simpleParticle(name: String, config: InstanceConsumer<SimpleParticleBuilder> = InstanceConsumer {}) =
        SimpleParticleBuilder(this, name).configure(config)

    /**
     * Registers a core shader injector.
     */
    fun coreShaderInjector(shaderLocation: ResourceLocation, shaderType: ShaderType, debug: Boolean = false, parser: ParsinatorBuilder.() -> ShaderInjectorBase.Builder.() -> (ParsinatorParserOutput) -> String) {
        if (isServer) return
        val injector = CoreShaderInjector(modId, shaderType, shaderLocation.toString(), debug)
        injector.parsinator = Parsinator {
            injector.buildFunc = parser()
        }
        injector.init()
        when(shaderType) {
            ShaderType.FRAGMENT -> ShaderInjectors.coreFragmentInjectors[shaderLocation.toString()] = injector
            ShaderType.VERTEX -> ShaderInjectors.coreVertexInjectors[shaderLocation.toString()] = injector
        }
    }

    /**
     * Register spawn conditions.
     */
    fun spawnConditions(name: String, ctor: () -> SpawnConditions) =
        generic(BCRegistries.SPAWN_CONDITIONS_KEY, name, ctor)

    /**
     * Register an [NbtSerializable] object as a data attachment for entities with a given ID and default value constructor.
     */
    fun <T : NbtSerializable> entityDataAttachment(id: String, ctor: () -> T): EntityDataAttachment<T> =
        PlatformAttachments.registerEntity(this, id, null, ctor)
    /**
     * Register an [NbtSerializable] object as a data attachment for entities with a given ID and default value constructor.
     */
    fun <T : NbtSerializable> entityDataAttachment(id: String, sync: ByteArrayConverter<T>, ctor: () -> T): EntityDataAttachment<T> =
        PlatformAttachments.registerEntity(this, id, sync, ctor)
    /**
     * Register an [NbtSerializable] object as a data attachment for chunks with a given ID and default value constructor.
     */
    fun <T : NbtSerializable> chunkDataAttachment(id: String, sync: ByteArrayConverter<T>, ctor: () -> T): ChunkDataAttachment<T> =
        PlatformAttachments.registerChunk(this, id, sync, ctor)
    /**
     * Register an [NbtSerializable] object as a data attachment for chunks with a given ID and default value constructor.
     */
    fun <T : NbtSerializable> chunkDataAttachment(id: String, ctor: () -> T): ChunkDataAttachment<T> =
        PlatformAttachments.registerChunk(this, id, null, ctor)
    /**
     * Register an [NbtSerializable] object as a data attachment for dimensions with a given ID and default value constructor.
     */
    fun <T : NbtSerializable> levelDataAttachment(id: String, ctor: () -> T): LevelDataAttachment<T> =
        PlatformAttachments.registerLevel(this, id, null, ctor)
    /**
     * Register an [NbtSerializable] object as a data attachment for dimensions with a given ID and default value constructor.
     */
    fun <T : NbtSerializable> levelDataAttachment(id: String, sync: ByteArrayConverter<T>, ctor: () -> T): LevelDataAttachment<T> =
        PlatformAttachments.registerLevel(this, id, sync, ctor)
    /**
     * Register an [NbtSerializable] object as a data attachment for block entities with a given ID and default value constructor.
     */
    fun <T : NbtSerializable> blockEntityDataAttachment(id: String, sync: ByteArrayConverter<T>, ctor: () -> T): BlockEntityDataAttachment<T> =
        PlatformAttachments.registerBlockEntity(this, id, sync, ctor)
    /**
     * Register an [NbtSerializable] object as a data attachment for block entities with a given ID and default value constructor.
     */
    fun <T : NbtSerializable> blockEntityDataAttachment(id: String, ctor: () -> T): BlockEntityDataAttachment<T> =
        PlatformAttachments.registerBlockEntity(this, id, null, ctor)
    /**
     * Register Data Component with id and builder
     */
    fun <T> dataComponent(
        id: String, builder: (DataComponentType.Builder<T>) -> DataComponentType.Builder<T>
    ): RegistryEntry<DataComponentType<*>, DataComponentType<T>> = generic(Registries.DATA_COMPONENT_TYPE, id) {
        builder(DataComponentType.builder()).build()
    }

    /**
     * Register a model layer.
     * THIS CAN ONLY BE DONE CLIENT-SIDE!
     */
    @SideOnly(Side.CLIENT)
    fun modelLayer(loc: ModelLayerLocation, def: Supplier<LayerDefinition>) {
        ClientEntityHandler.addLayer(loc, def)
    }

    /**
     * TODO: docs
     */
    fun <A> memoryModule(name: String, codec: Codec<A>): MemoryModuleType<A> {
        val memory = MemoryModuleType<A>(Optional.of(codec))
        generic(Registries.MEMORY_MODULE_TYPE, name) { memory }
        return memory
    }

    /**
     * TODO: docs
     */
    fun <E : LivingEntity> sensor(name: String, sensor: Sensor<E>): SensorType<Sensor<E>> {
        val ty = SensorTypeInvoker.`bc$newType` { sensor }
        generic(Registries.SENSOR_TYPE, name) { ty }
        return ty
    }

    /**
     * TODO: docs
     */
    fun activity(name: String): Activity {
        val act = Activity("$modId:$name")
        generic(Registries.ACTIVITY, name) { act }
        return act
    }

    /**
     * Register a [PreparableReloadListener] to be registered on the loader's side.
     */
    fun reloadListener(listener: PreparableReloadListener) {
        reloadListeners.add(listener)
    }

    /**
     * Register all items in the registration queue.
     */
    fun registerAll(handler: RegistrationHandler) = registrationQueue.forEach { it.accept(handler) }

    @ApiStatus.Internal
    fun goLive(handler: RegistrationHandler) {
        check(liveHandler == null) { "BrokenReg '$modId' was already drained" }
        registrationQueue.forEach { it.accept(handler) }
        registrationQueue.clear()
        liveHandler = handler
    }

    @ApiStatus.Internal
    fun takeQueue(): List<BuiltObject<*, *, *>> = registrationQueue.toList().also { registrationQueue.clear() }

    /**
     * Register all the data generators to the provided [consumer] with the provided [output].
     */
    fun registerDataGenerators(
        output: PackOutput, registries: CompletableFuture<HolderLookup.Provider>, consumer: (DataProvider) -> Unit
    ) {
        this.registries = registries.join()
        consumer(AdvancementGenerator(output, this))
        consumer(BlockModelGenerator(output, this))
        consumer(BlockStateGenerator(output, this))
        consumer(ItemModelGenerator(output, this))
        consumer(JukeboxSongGenerator(output, this))
        consumer(LootTableGenerator(output, this))
        consumer(DamageTypeGenerator(output, this))
        consumer(LangGenerator(output, this))
        consumer(TagGenerator(output, this))
        consumer(VanillaTagGenerator(output, this))
        consumer(BuiltInTagGenerator(output, this))
        consumer(SoundGenerator(output, this))
        consumer(RecipeGenerator(output, this))
        consumer(TrimGenerator(output, this))
        consumer(TrimAtlasGenerator(output, this))
    }
}
