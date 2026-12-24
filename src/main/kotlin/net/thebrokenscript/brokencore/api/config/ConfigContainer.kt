package net.thebrokenscript.brokencore.api.config

import net.minecraft.client.Minecraft
import net.minecraft.core.RegistryAccess
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.FriendlyByteBuf
import net.neoforged.fml.config.ModConfig
import net.neoforged.neoforge.common.ModConfigSpec
import net.thebrokenscript.brokencore.api.network.PacketSender
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.registry.BrokenReg
import net.thebrokenscript.brokencore.impl.registry.BCPackets
import java.util.*
import java.util.concurrent.CompletableFuture.runAsync

/**
 * Holds a set of configurations for a mod.
 * Use [register] to register configurations. (one per [ModConfig.Type], for now!)
 * Call [init] during mod construction to register the configs with the platform,
 * and to generate the language entries for each option.
 *
 * @property[reg] The mod registry instance for the mod owning this config container.
 * @see Config
 */
open class ConfigContainer(private val reg: BrokenReg) {
    private val configs = EnumMap<ModConfig.Type, Config.Base>(ModConfig.Type::class.java)

    val id = reg.modId

    var isLoaded = false; private set

    /**
     * Get the config instance for the given type.
     * @throws IllegalStateException if no config is registered for the given type.
     */
    fun byType(type: ModConfig.Type) = configs[type] ?: error("No config registered for type $type")

    /**
     * Get all registered configs keyed by their [ModConfig.Type].
     */
    fun all(): Map<ModConfig.Type, Config.Base> = configs

    /**
     * Register a config instance using the given factory.
     * Use as such:
     * ```kotlin
     * val clientConfig = register { ClientConfig() }
     * val serverConfig = register { ServerConfig() }
     * ```
     * or see the overload of this function for a more concise way of initializing.
     */
    protected fun <T : Config.Base> register(factory: () -> T): T {
        val config = factory()
        val side = config.type

        if (configs.containsKey(side)) error("Config for side $side already registered!")
        val spec = ModConfigSpec.Builder().let {
            config.registerAll(it)
            it.build()
        }

        config.specification = spec
        configs[side] = config
        return config
    }

    /**
     * Register a config instance of the given type.
     * The type must have an empty constructor.
     * Use as such:
     * ```kotlin
     * val clientConfig = register<ClientConfig>()
     * val serverConfig = register<ServerConfig>()
     *
     * // requires:
     * class ClientConfig() : Config.Base(CLIENT) { ... }
     * class ServerConfig() : Config.Base(SERVER) { ... }
     * ```
     */
    protected inline fun <reified T : Config.Base> register(): T {
        val constructor =
            T::class.constructors.firstOrNull { it.parameters.isEmpty() }
                ?: error("No empty constructor found for config class ${T::class.qualifiedName}")
        return register { constructor.call() }
    }

    private fun updatePacket(cfg: Config.Base) {
        // Server configs don't need to be sent to the client except when joining, which neo should handle
        if (!PlatformUtil.isClientSide()) return

        // Client configs don't need to be synced to the server
        if (cfg.type == ModConfig.Type.CLIENT) return

        if (!isConnectedToServer()) return

        val packet = BCPackets.CONFIG_UPDATE.of(
            ConfigSerializer.serialize(id, cfg, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY))
        )

        PacketSender.sendToServer(packet)
    }

    private fun isConnectedToServer(): Boolean {
        val minecraft = Minecraft.getInstance()

        if (minecraft.isSingleplayer) return false

        return minecraft.connection != null && minecraft.connection!!.connection.isConnected
    }

    fun onLoad(config: ModConfig) {
        val cfg = configs[config.type] ?: return

        cfg.onLoad()
        updatePacket(cfg)
        isLoaded = true
    }

    fun onReload(config: ModConfig) {
        val cfg = configs[config.type] ?: return

        cfg.onReload()
        updatePacket(cfg)
    }

    fun onUnload(config: ModConfig) {
        isLoaded = false
        configs[config.type]?.onUnload()
    }

    /**
     * Initialize the config container. Call this during mod construction.
     */
    fun init() {
        for ((type, cfg) in configs) {
            PlatformUtil.registerConfig(id, type, cfg.specification)
        }

        PlatformUtil.registerConfigListeners(this)

        for (cfg in configs.values) {
            cfg.genLang(reg)
        }
    }

    companion object {
        fun onUpdate(data: FriendlyByteBuf) {
            val modId = data.readUtf()
            val type = data.readEnum(ModConfig.Type::class.java)

            // horrible reflection for now, i blame fuzs
            val modConfigsClass =
                runCatching { Class.forName("net.neoforged.fml.config.ModConfigs") }.getOrNull() ?: return
            val configSet = runCatching {
                modConfigsClass.getMethod("getConfigSet", ModConfig.Type::class.java).invoke(null, type)
            }.getOrNull() as? Iterable<*> ?: return

            val target = configSet.firstOrNull {
                it != null && runCatching {
                    it.javaClass.getMethod("getModId").invoke(it) as? String
                }.getOrNull() == modId
            } ?: return

            val spec =
                runCatching { target.javaClass.getMethod("getSpec").invoke(target) }.getOrNull() as? ModConfigSpec
                    ?: return

            ConfigSerializer.deserialize(spec, data)

            // FIXME: i dont know if this is correct

            runAsync { spec.save() }
        }
    }
}