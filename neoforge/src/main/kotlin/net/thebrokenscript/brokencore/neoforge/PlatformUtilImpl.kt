package net.thebrokenscript.brokencore.neoforge

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.neoforged.api.distmarker.Dist
import net.neoforged.fml.ModList
import net.neoforged.fml.config.IConfigSpec
import net.neoforged.fml.config.ModConfig
import net.neoforged.fml.event.config.ModConfigEvent
import net.neoforged.fml.loading.FMLEnvironment
import net.neoforged.fml.loading.FMLLoader
import net.neoforged.fml.loading.FMLPaths
import net.neoforged.fml.loading.LoadingModList
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.ViewportEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.data.loading.DatagenModLoader
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import net.neoforged.neoforge.event.tick.ServerTickEvent
import net.thebrokenscript.brokencore.api.BCApi
import net.thebrokenscript.brokencore.api.config.ConfigContainer
import net.thebrokenscript.brokencore.api.platform.CameraAngles
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.util.Side
import org.apache.maven.artifact.versioning.ComparableVersion
import java.nio.file.Path
import java.util.stream.Stream
import kotlin.io.path.toPath
import kotlin.jvm.optionals.getOrNull

class PlatformUtilImpl : PlatformUtil {
    override fun isClientSide() = FMLLoader.getDist().isClient
    override fun isProduction() = FMLEnvironment.production
    override fun isDataGen() = DatagenModLoader.isRunningDataGen()
    override fun getModJarPath() = ModList.get().getModFileById(BCApi.MOD_ID).file.filePath.toString()
    override fun getFile(resourceLocation: ResourceLocation) =
        ModList.get().getModContainerById(resourceLocation.namespace).getOrNull()?.modInfo?.owningFile?.file?.findResource(
            resourceLocation.path
        )
    override fun isModLoaded(modId: String) = ModList.get().isLoaded(modId)
    override fun isModLoadedEarly(modId: String) = LoadingModList.get().getModFileById(modId) != null
    override fun configDir(): Path = FMLPaths.CONFIGDIR.get()

    override fun getModVersion(modId: String): String =
        ModList.get().getModContainerById(modId)
            .map { it.modInfo.version.toString() }
            .orElse("unknown") ?: "unknown"

    fun getModVersionEarly(modId: String): String =
        LoadingModList.get().mods
            .find { it.modId == modId }
            ?.version?.toString()
            ?: "unknown"

    override fun isModVersionAtMost(modId: String, maxVersion: String): Boolean {
        val current = getModVersionEarly(modId).takeIf { it != "unknown" } ?: return false
        return ComparableVersion(current) <= ComparableVersion(maxVersion)
    }

    override fun modList() = buildList {
        LoadingModList.get().mods.forEach {
            add(it.modId)
        }
    }

    override fun gameDir(): Path = FMLPaths.GAMEDIR.get()

    override fun getSide() = when (FMLLoader.getDist()) {
        Dist.CLIENT -> Side.CLIENT
        Dist.DEDICATED_SERVER -> Side.SERVER
    }

    override fun runWhenOn(side: Side, func: () -> () -> Unit) = when (side) {
        Side.CLIENT -> if (FMLLoader.getDist().isClient) func()() else Unit
        Side.SERVER -> if (FMLLoader.getDist().isDedicatedServer) func()() else Unit
        Side.BOTH -> func()()
    }

    override fun registerConfig(id: String, type: ModConfig.Type, spec: IConfigSpec) {
        ModList
            .get()
            .getModContainerById(id)
            .orElseThrow { RuntimeException("Mod container with ID $id not found") }
            .registerConfig(type, spec)
    }

    override fun registerConfigListeners(container: ConfigContainer) {
        val b =
            ModList
                .get()
                .getModContainerById(container.id)
                .orElseThrow { RuntimeException("Mod container with ID ${container.id} not found") }.eventBus
                ?: error("Mod container with ID ${container.id} has no event bus")

        b.addListener<ModConfigEvent.Loading> { container.onLoad(it.config) }
        b.addListener<ModConfigEvent.Reloading> { container.onReload(it.config) }
        b.addListener<ModConfigEvent.Unloading> { container.onUnload(it.config) }
    }

    override fun findClasspathResources(classLoader: ClassLoader): Stream<Path>? =
        classLoader.resources("").map { it.toURI()?.toPath() }.filter { it != null }.map { it!! }

    override fun onServerTickEnd(listener: (MinecraftServer) -> Unit) {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post::class.java) { listener(it.server) }
    }

    override fun onPlayerLoggedOut(listener: (ServerPlayer) -> Unit) {
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent::class.java) { e ->
            (e.entity as? ServerPlayer)?.let(listener)
        }
    }

    override fun onClientTickEnd(listener: () -> Unit) {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post::class.java) { listener() }
    }

    override fun onComputeCameraAngles(listener: (CameraAngles) -> Unit) {
        NeoForge.EVENT_BUS.addListener<ViewportEvent.ComputeCameraAngles> { e ->
            val angles = CameraAngles(e.yaw, e.pitch, e.roll, e.partialTick)
            listener(angles)
            e.yaw = angles.yaw
            e.pitch = angles.pitch
            e.roll = angles.roll
        }
    }
}