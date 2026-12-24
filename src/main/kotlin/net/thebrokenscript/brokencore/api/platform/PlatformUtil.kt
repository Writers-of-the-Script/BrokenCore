package net.thebrokenscript.brokencore.api.platform

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.neoforged.fml.config.IConfigSpec
import net.neoforged.fml.config.ModConfig
import net.thebrokenscript.brokencore.api.config.ConfigContainer
import net.thebrokenscript.brokencore.api.util.Side
import java.nio.file.Path
import java.util.*
import java.util.stream.Stream

class CameraAngles(
    var yaw: Float,
    var pitch: Float,
    var roll: Float,
    val partialTick: Double,
)

interface PlatformUtil {
    fun isClientSide(): Boolean
    fun isProduction(): Boolean
    fun isDataGen(): Boolean
    fun getModJarPath(): String
    fun getFile(resourceLocation: ResourceLocation): Path?
    fun getSide(): Side
    fun isModLoaded(modId: String): Boolean
    fun modList(): List<String>
    fun isModLoadedEarly(modId: String): Boolean
    fun runWhenOn(side: Side, func: () -> () -> Unit)
    fun configDir(): Path
    fun registerConfig(id: String, type: ModConfig.Type, spec: IConfigSpec)
    fun registerConfigListeners(container: ConfigContainer)
    fun getModVersion(modId: String): String
    fun isModVersionAtMost(modId: String, maxVersion: String): Boolean
    fun gameDir(): Path
    fun savesDir(): Path = gameDir().resolve("saves")
    fun findClasspathResources(classLoader: ClassLoader): Stream<Path>?

    // idk if this is useless to do, but i think this is the correct way to do this.
    fun onServerTickEnd(listener: (MinecraftServer) -> Unit)
    fun onPlayerLoggedOut(listener: (ServerPlayer) -> Unit)
    fun onClientTickEnd(listener: () -> Unit)
    fun onComputeCameraAngles(listener: (CameraAngles) -> Unit)

    private class DummyPlatformUtil : PlatformUtil {
        override fun isClientSide(): Boolean = true
        override fun isProduction(): Boolean = false
        override fun isDataGen(): Boolean = false
        override fun getModJarPath(): String = throw UnsupportedOperationException()
        override fun getFile(resourceLocation: ResourceLocation): Path = throw UnsupportedOperationException()
        override fun modList(): List<String> = throw UnsupportedOperationException()
        override fun getSide(): Side = Side.BOTH
        override fun isModLoaded(modId: String): Boolean = false
        override fun isModLoadedEarly(modId: String): Boolean = false
        override fun runWhenOn(side: Side, func: () -> () -> Unit) = func()()
        override fun configDir(): Path = throw UnsupportedOperationException()
        override fun getModVersion(modId: String) = throw UnsupportedOperationException()
        override fun isModVersionAtMost(modId: String, maxVersion: String): Boolean =
            throw UnsupportedOperationException()

        override fun gameDir(): Path = throw UnsupportedOperationException()

        override fun registerConfig(
            id: String, type: ModConfig.Type, spec: IConfigSpec
        ) = throw UnsupportedOperationException()

        override fun registerConfigListeners(container: ConfigContainer) = throw UnsupportedOperationException()
        override fun findClasspathResources(classLoader: ClassLoader): Stream<Path>? = Stream.empty()

        override fun onServerTickEnd(listener: (MinecraftServer) -> Unit) {}
        override fun onPlayerLoggedOut(listener: (ServerPlayer) -> Unit) {}
        override fun onClientTickEnd(listener: () -> Unit) {}
        override fun onComputeCameraAngles(listener: (CameraAngles) -> Unit) {}
    }

    companion object :
        PlatformUtil by if (System.getenv().containsKey("TEST_ENV")) DummyPlatformUtil() else ServiceLoader.load(
            PlatformUtil::class.java
        ).first()
}
