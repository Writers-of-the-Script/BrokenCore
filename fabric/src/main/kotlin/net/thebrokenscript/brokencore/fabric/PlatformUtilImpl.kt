package net.thebrokenscript.brokencore.fabric

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeModConfigEvents
import net.fabricmc.api.EnvType
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.ModContainer
import net.fabricmc.loader.api.SemanticVersion
import net.fabricmc.loader.api.metadata.ModDependency
import net.fabricmc.loader.api.metadata.ModOrigin
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.neoforged.fml.config.IConfigSpec
import net.neoforged.fml.config.ModConfig
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.config.ConfigContainer
import net.thebrokenscript.brokencore.api.platform.CameraAngles
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.util.Side
import java.io.File
import java.nio.file.FileSystem
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import java.util.stream.Stream
import kotlin.io.path.extension
import kotlin.jvm.optionals.getOrNull

class PlatformUtilImpl : PlatformUtil {
    override fun isClientSide() = FabricLoader.getInstance().environmentType == EnvType.CLIENT
    override fun isProduction() = !FabricLoader.getInstance().isDevelopmentEnvironment
    override fun isDataGen() = System.getProperty("fabric-api.datagen") != null
    override fun configDir(): Path = FabricLoader.getInstance().configDir

    override fun getModVersion(modId: String): String =
        FabricLoader.getInstance().getModContainer(modId).get().metadata.version.friendlyString

    override fun isModVersionAtMost(modId: String, maxVersion: String): Boolean {
        val container = FabricLoader.getInstance().getModContainer(modId).orElse(null) ?: return false
        val current = container.metadata.version
        val max = SemanticVersion.parse(maxVersion)
        return current <= max
    }

    override fun gameDir(): Path = FabricLoader.getInstance().gameDir


    override fun getModJarPath() =
        FabricLoader.getInstance().getModContainer(BCApi.MOD_ID).get().origin.paths.first().toString()

    override fun getFile(resourceLocation: ResourceLocation): Path? =
        FabricLoader.getInstance().getModContainer(
            resourceLocation.namespace
        ).getOrNull()?.findPath(resourceLocation.path)?.getOrNull()


    override fun getSide() = when (FabricLoader.getInstance().environmentType) {
        EnvType.CLIENT -> Side.CLIENT
        EnvType.SERVER -> Side.SERVER
        // to make IDE shut up
        else -> Side.BOTH
    }

    override fun isModLoaded(modId: String) = FabricLoader.getInstance().isModLoaded(modId)
    override fun isModLoadedEarly(modId: String) = FabricLoader.getInstance().isModLoaded(modId)

    override fun runWhenOn(side: Side, func: () -> () -> Unit) = when (side) {
        Side.CLIENT -> if (FabricLoader.getInstance().environmentType == EnvType.CLIENT) func()() else Unit
        Side.SERVER -> if (FabricLoader.getInstance().environmentType == EnvType.SERVER) func()() else Unit
        Side.BOTH -> func()()
    }

    override fun registerConfig(id: String, type: ModConfig.Type, spec: IConfigSpec) {
        NeoForgeConfigRegistry.INSTANCE.register(id, type, spec)
    }

    override fun registerConfigListeners(container: ConfigContainer) {
        NeoForgeModConfigEvents.loading(container.id).register(container::onLoad)
        NeoForgeModConfigEvents.reloading(container.id).register(container::onReload)
        NeoForgeModConfigEvents.unloading(container.id).register(container::onUnload)
    }

    override fun modList() = buildList {
        FabricLoader.getInstance().allMods.forEach {
            add(it.metadata.name)
        }
    }

    // THIS IS SO DUMB

    override fun findClasspathResources(classLoader: ClassLoader): Stream<Path> {
        val loader = FabricLoader.getInstance()

        val modRoots = loader.allMods.asSequence()
            .filter { it.metadata.type != "builtin" }
            .filter { it.metadata.id == BCApi.MOD_ID || it.dependsOnBrokenCore() }
            .flatMap { it.rootPaths }

        val devRoots =
            if (loader.isDevelopmentEnvironment) devProjectRoots(loader) else emptySequence()

        return (modRoots + devRoots).distinct().toList().stream()
    }

    private val kinds = EnumSet.of(
        ModDependency.Kind.DEPENDS, ModDependency.Kind.RECOMMENDS, ModDependency.Kind.SUGGESTS
    )

    private fun ModContainer.dependsOnBrokenCore() =
        metadata.dependencies.any { it.modId == BCApi.MOD_ID && it.kind in kinds }

    private fun devProjectRoots(loader: FabricLoader): Sequence<Path> {
        val ownedByMods = loader.allMods
            .filter { it.origin.kind == ModOrigin.Kind.PATH }
            .flatMap { it.origin.paths }
            .map { it.toAbsolutePath().normalize() }
            .toSet()

        // most people won't need this, but keeping it in
        val extra = System.getProperty("brokencore.scan.extraPaths").orEmpty()

        return (System.getProperty("java.class.path").orEmpty() + File.pathSeparator + extra)
            .split(File.pathSeparator).asSequence()
            .filter { it.isNotBlank() }
            .map { Path.of(it).toAbsolutePath().normalize() }
            .filter { it !in ownedByMods && it.isProjectOutput() }
            .mapNotNull(::openRoot)
    }

    private fun Path.isProjectOutput(): Boolean {
        val segments = map { it.toString() }
        return "build" in segments && ".gradle" !in segments && ".m2" !in segments
    }

    private val zipFsCache = ConcurrentHashMap<Path, FileSystem>()

    private fun openRoot(path: Path): Path? = when {
        Files.isDirectory(path) -> path
        path.extension == "jar" && Files.isRegularFile(path) ->
            zipFsCache.computeIfAbsent(path) { FileSystems.newFileSystem(it) }.getPath("/")
        else -> null
    }

    override fun onServerTickEnd(listener: (MinecraftServer) -> Unit) {
        ServerTickEvents.END_SERVER_TICK.register { server -> listener(server) }
    }

    override fun onPlayerLoggedOut(listener: (ServerPlayer) -> Unit) {
        ServerPlayConnectionEvents.DISCONNECT.register { handler, _ -> listener(handler.player) }
    }

    override fun onClientTickEnd(listener: () -> Unit) {
        ClientTickEvents.END_CLIENT_TICK.register { listener() }
    }

    override fun onComputeCameraAngles(listener: (CameraAngles) -> Unit) {
        FabricCameraAngles.add(listener)
    }
}