package net.thebrokenscript.brokencore.neoforge

import com.mojang.serialization.Codec
import net.minecraft.client.renderer.ItemBlockRenderTypes
import net.minecraft.client.renderer.RenderType
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.WoodType
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModList
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.data.event.GatherDataEvent
import net.neoforged.neoforge.event.AddReloadListenerEvent
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.registries.*
import net.thebrokenscript.brokencore.api.platform.PlatformRegistries
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.api.registry.objects.RegistryEntry
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.config.BCConfigs
import net.thebrokenscript.brokencore.impl.registry.RegistrationHandler
import net.thebrokenscript.brokencore.neoforge.fluids.DelegateFluidExtensions
import net.thebrokenscript.brokencore.neoforge.fluids.DelegateFluidType
import net.thebrokenscript.brokencore.neoforge.fluids.FluidMapper
import kotlin.jvm.optionals.getOrNull

class PlatformRegistriesImpl : PlatformRegistries {
    private val registeredFluids = linkedMapOf<ResourceLocation, DelegateFluidType>()

    override fun <T> registerRegistry(registry: Registry<T>): Registry<T> =
        registry.also { PlatformRegistryEvents.registries.add(it) }

    @Suppress("UNCHECKED_CAST")
    override fun <T> registerDatapackRegistry(
        registry: ResourceKey<Registry<T>>,
        codec: Codec<T>
    ): ResourceKey<Registry<T>> =
        registry.also { PlatformRegistryEvents.dynamicRegistries.add((it to codec) as Pair<ResourceKey<Registry<*>>, Codec<*>>) }

    override fun <T> createSyncedRegistry(key: ResourceKey<Registry<T>>): Registry<T> {
        return registerRegistry(RegistryBuilder(key).sync(true).create())
    }

    override fun <T> createDefaultedSyncedRegistry(
        key: ResourceKey<Registry<T>>, defaultKey: ResourceKey<T>
    ): Registry<T> = registerRegistry(RegistryBuilder(key).defaultKey(defaultKey).sync(true).create())

    override fun registerWoodType(modId: String, woodType: WoodType): WoodType = WoodType.register(woodType)
    override fun registerBlockSetType(
        modId: String,
        blockSetType: BlockSetType
    ): BlockSetType = BlockSetType.register(blockSetType)

    override fun creativeTabBuilder(): CreativeModeTab.Builder = CreativeModeTab.builder()

    override fun setup(reg: BrokenReg) {
        val modBus = checkNotNull(
            ModList.get().getModContainerById(reg.modId).getOrNull()?.eventBus
        ) { "Could not get mod event bus for ${reg.modId}!" }

        modBus.addListener(RegisterEvent::class.java) { event ->
            reg.registerAll(object : RegistrationHandler {
                override fun <R, T : R, E : RegistryEntry<R, T>> register(
                    registry: ResourceKey<Registry<R>>,
                    id: ResourceLocation,
                    getter: () -> T,
                    callback: (E) -> Unit,
                    entryCtor: (ResourceKey<R>) -> E
                ): E {
                    val entry = entryCtor(ResourceKey.create(registry, id))

                    if (event.registryKey == registry) {
                        if (BCConfigs.startup.debug.registryDebugLogging) {
                            BrokenCore.LOGGER.debug("Registering {} to registry {}...", id, registry.location())
                        }

                        event.register(registry, id, getter)
                        callback(entry)
                    }

                    return entry
                }
            })

            for ([k, v] in reg.fluidInfos) {
                event.register(
                    NeoForgeRegistries.Keys.FLUID_TYPES, k
                ) { FluidMapper.fluidType(v).also { registeredFluids[k] = it } }
            }
        }

        // Should only ever run on the client, so the lambda should be ok with the @OnlyIn stuff
        modBus.addListener(FMLClientSetupEvent::class.java) { event ->
            event.enqueueWork {
                for ([_, v] in reg.fluids) {
                    ItemBlockRenderTypes.setRenderLayer(v.get(), RenderType.translucent())
                }
            }
        }

        // Should only ever run on the client, so the lambda should be ok with the @OnlyIn stuff
        modBus.addListener(RegisterClientExtensionsEvent::class.java) { event ->
            for ([k, info] in reg.fluidInfos) {
                event.registerFluidType(DelegateFluidExtensions(info), registeredFluids[k])
            }
        }

        modBus.addListener(BuildCreativeModeTabContentsEvent::class.java) { event ->
            val contents = reg.creativeTabs[event.tabKey] ?: return@addListener

            for (item in contents) {
                val stack = BuiltInRegistries.ITEM.getOrThrow(item).defaultInstance

                if (!event.parentEntries.contains(stack)) event.accept(stack)
            }
        }

        modBus.addListener(GatherDataEvent::class.java) { event ->
            reg.registerDataGenerators(
                event.generator.packOutput, event.lookupProvider, event::addProvider
            )

            if (reg.biomeSpawns.isNotEmpty()) {
                event.generator.addProvider(
                    event.includeServer(), BiomeSpawnGenerator(event.generator.packOutput, reg)
                )
            }
        }

        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent::class.java) {
            reg.reloadListeners.forEach { listener ->
                it.addListener(listener)
            }
        }
    }
}

@EventBusSubscriber
object PlatformRegistryEvents {
    internal val registries = mutableListOf<Registry<*>>()
    internal val dynamicRegistries = mutableListOf<Pair<ResourceKey<Registry<*>>, Codec<*>>>()

    @JvmStatic
    @SubscribeEvent
    fun register(ev: NewRegistryEvent) {
        registries.forEach { ev.register(it) }
    }

    @Suppress("UNCHECKED_CAST")
    @JvmStatic
    @SubscribeEvent
    fun <T> register(ev: DataPackRegistryEvent.NewRegistry) {
        dynamicRegistries.forEach { (val first, val second) ->
            ev.dataPackRegistry(first as ResourceKey<Registry<T>>, second as Codec<T>)
        }
    }
}
