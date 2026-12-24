package net.thebrokenscript.brokencore.fabric

import com.mojang.serialization.Codec
import io.github.fabricators_of_create.porting_lib.resources.events.AddReloadListenersEvent
import net.fabricmc.api.EnvType
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry
import net.fabricmc.fabric.api.event.registry.DynamicRegistries
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder
import net.fabricmc.fabric.api.event.registry.RegistryAttribute
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents
import net.fabricmc.fabric.api.`object`.builder.v1.block.type.BlockSetTypeBuilder
import net.fabricmc.fabric.api.`object`.builder.v1.block.type.WoodTypeBuilder
import net.fabricmc.fabric.api.`object`.builder.v1.entity.FabricDefaultAttributeRegistry
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.data.DataProvider
import net.minecraft.resources.RegistryDataLoader
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.util.profiling.ProfilerFiller
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.WoodType
import net.minecraft.world.level.material.Fluid
import net.thebrokenscript.brokencore.api.fluids.BaseFlowingFluid
import net.thebrokenscript.brokencore.api.fluids.FluidInfo
import net.thebrokenscript.brokencore.api.platform.PlatformRegistries
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.objects.EntityAttributeDefaults
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry
import net.thebrokenscript.brokencore.api.util.RegistryUtil
import net.thebrokenscript.brokencore.fabric.fluids.DelegateFluidRenderHandler
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.registry.RegistrationHandler
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executor
import kotlin.jvm.optionals.getOrNull

class PlatformRegistriesImpl : PlatformRegistries {
    override fun <T> registerRegistry(registry: Registry<T>): Registry<T> = registry

    override fun <T> createSyncedRegistry(key: ResourceKey<Registry<T>>): Registry<T> =
        registerRegistry(FabricRegistryBuilder.createSimple(key).attribute(RegistryAttribute.SYNCED).buildAndRegister())

    override fun <T> createDefaultedSyncedRegistry(
        key: ResourceKey<Registry<T>>, defaultKey: ResourceKey<T>
    ): Registry<T> = registerRegistry(
        FabricRegistryBuilder
            .createDefaulted(key, defaultKey.location())
            .attribute(RegistryAttribute.SYNCED)
            .buildAndRegister()
    )

    override fun <T> registerDatapackRegistry(
        registry: ResourceKey<Registry<T>>,
        codec: Codec<T>
    ) = registry.also { DynamicRegistries.registerSynced(registry, codec) }
    private val isClient = FabricLoader.getInstance().environmentType == EnvType.CLIENT

    private val registeredFluids = mutableSetOf<FluidInfo>()

    private val pendingClientSetup = mutableListOf<Any>()

    private var draining = false

    private fun flushClientSetup() {
        pendingClientSetup.removeAll { tryClientSetup(it) }
    }
    override fun registerWoodType(modId: String, woodType: WoodType): WoodType = WoodTypeBuilder.copyOf(woodType).register(
        ResourceLocation.fromNamespaceAndPath(modId, woodType.name), woodType.setType
    ).let { woodType }

    override fun registerBlockSetType(
        modId: String,
        blockSetType: BlockSetType
    ): BlockSetType = BlockSetTypeBuilder.copyOf(blockSetType).register(
        ResourceLocation.fromNamespaceAndPath(modId, blockSetType.name)
    ).let { blockSetType }

    private fun tryClientSetup(obj: Any): Boolean {
        if (obj is BaseFlowingFluid) {
            val source = runCatching { obj.source }.getOrNull() ?: return false
            val flowing = runCatching { obj.flowing }.getOrNull() ?: return false

            if (registeredFluids.add(obj.fluidInfo)) {
                FluidRenderHandlerRegistry.INSTANCE.register(source, flowing, DelegateFluidRenderHandler(obj.fluidInfo))
            }
        }

        if (obj is Fluid) BlockRenderLayerMap.INSTANCE.putFluid(obj, RenderType.translucent())

        return true
    }

    private val dataDrivenRegistries: Set<ResourceKey<*>> by lazy {
        buildSet {
            DynamicRegistries.getDynamicRegistries().forEach { add(it.key()) }
            RegistryDataLoader.DIMENSION_REGISTRIES.forEach { add(it.key()) }

            add(Registries.ADVANCEMENT)
            add(Registries.RECIPE)
            add(Registries.LOOT_TABLE)
            add(Registries.PREDICATE)
            add(Registries.ITEM_MODIFIER)
        }
    }

    private val handler = object : RegistrationHandler {
        override fun <R, T : R, E : RegistryEntry<R, T>> register(
            registry: ResourceKey<Registry<R>>,
            id: ResourceLocation,
            getter: () -> T,
            callback: (E) -> Unit,
            entryCtor: (ResourceKey<R>) -> E,
        ): E {
            val entry = entryCtor(ResourceKey.create(registry, id))

            val target = RegistryUtil.getRegistry(registry)
            if (target == null) {
                check(registry in dataDrivenRegistries) {
                    "Registry ${registry.location()} does not exist (registering $id)"
                }
                return entry.also(callback)
            }

            val value = getter() ?: error("Getter for $id (${registry.location()}) returned null")
            Registry.register<R, T>(target, id, value)

            if (value is EntityType<*>) {
                EntityAttributeDefaults.get(id)?.let { supplier ->
                    @Suppress("UNCHECKED_CAST")
                    FabricDefaultAttributeRegistry.register(value as EntityType<out LivingEntity>, supplier())
                }
            }

            if (isClient) {
                pendingClientSetup += value as Any
                if (!draining) flushClientSetup()
            }

            return entry.also(callback)
        }
    }

    private val pending = CopyOnWriteArrayList<BrokenReg>()
    @Volatile private var drained = false

    override fun setup(reg: BrokenReg) {
        if (drained) reg.goLive(handler) else pending += reg

        ItemGroupEvents.MODIFY_ENTRIES_ALL.register { group, entries ->
            val key = BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(group).getOrNull() ?: return@register
            val contents = reg.creativeTabs[key] ?: return@register

            for (item in contents) {
                val stack = BuiltInRegistries.ITEM.getOrThrow(item).defaultInstance
                if (!entries.displayStacks.contains(stack)) entries.accept(stack)
            }
        }

        BCDataGenFabric.providers += BCDataGenFabric.Entry(reg.modId) { out, registries ->
            val list = mutableListOf<DataProvider>()
            reg.registerDataGenerators(out, registries, list::add)
            list
        }

        AddReloadListenersEvent.EVENT.register {
            reg.reloadListeners.forEachIndexed { idx, listener ->
                it.addListener(object : IdentifiableResourceReloadListener {
                    override fun getFabricId(): ResourceLocation = reg.id("registry_reload_listener_$idx")

                    override fun reload(
                        preparationBarrier: PreparableReloadListener.PreparationBarrier,
                        resourceManager: ResourceManager,
                        preparationsProfiler: ProfilerFiller,
                        reloadProfiler: ProfilerFiller,
                        backgroundExecutor: Executor,
                        gameExecutor: Executor
                    ): CompletableFuture<Void> = listener.reload(
                        preparationBarrier, resourceManager, preparationsProfiler,
                        reloadProfiler, backgroundExecutor, gameExecutor
                    )
                })
            }
        }

        reg.registerFabricBiomeSpawns()
    }

    private val order: List<ResourceKey<out Registry<*>>> = listOf(
        Registries.SOUND_EVENT,
        Registries.DATA_COMPONENT_TYPE,
        Registries.MOB_EFFECT,
        Registries.FLUID,
        Registries.BLOCK,
        Registries.ENTITY_TYPE,
        Registries.ITEM,
        Registries.BLOCK_ENTITY_TYPE,
        Registries.POTION,
    )

    private fun rank(key: ResourceKey<*>): Int =
        order.indexOf(key).let { if (it < 0) order.size else it }

    override fun ensureRegistered() {
        if (!drained) drainAll()
    }

    override fun creativeTabBuilder(): CreativeModeTab.Builder = FabricItemGroup.builder()

    @Synchronized
    fun drainAll() {
        if (drained) return
        drained = true // first: getters calling get() during the drain must not re-enter

        draining = true
        try {
            pending.flatMap { it.takeQueue() }
                .sortedBy { rank(it.registry) }
                .forEach { it.accept(handler) }
        } finally {
            draining = false
        }

        flushClientSetup()

        if (pendingClientSetup.isNotEmpty()) {
            BrokenCore.LOGGER.warn(
                "Client setup still pending after registration for: {}", pendingClientSetup
            )
        }

        pending.forEach { it.goLive(handler) }
        pending.clear()
    }
}