package net.thebrokenscript.brokencore.impl

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.thebrokenscript.brokencore.api.BCApi.MOD_ID
import net.thebrokenscript.brokencore.api.animation.gecko.AnimationTreeEnum
import net.thebrokenscript.brokencore.api.client.level.FakeTimeOfDay
import net.thebrokenscript.brokencore.api.engine.EventEngine
import net.thebrokenscript.brokencore.api.event.GameEvent.Companion.on
import net.thebrokenscript.brokencore.api.event.game.RegistryEvents
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.util.reflect.forceInitDirectInterfaceInheritors
import net.thebrokenscript.brokencore.api.util.reflect.forceInitializeClasses
import net.thebrokenscript.brokencore.impl.commands.BCCommands
import net.thebrokenscript.brokencore.impl.config.BCConfigs
import net.thebrokenscript.brokencore.impl.debug.DebugRegistries
import net.thebrokenscript.brokencore.impl.event.StoryEvents
import net.thebrokenscript.brokencore.impl.registry.BCReg
import net.thebrokenscript.brokencore.impl.resources.ReloadListener
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.jetbrains.annotations.ApiStatus

/**
 * The entrypoint for BrokenCore: The Broken Script's core library powering
 * all the functionality in the mod.
 *
 * Built for modders, by modders, of modders.
 *
 * This class initializes core functions, including the bedrock loader,
 * config system, and loading all classes that BrokenCore needs to load
 * with the [ForceRuntimeInit] annotation.
 *
 * It also exposes a tick handler which updates the [FakeTimeOfDay] system,
 * the [EventEngine], and other server-side ticked things.
 */
object BrokenCore {
    /**
     * BrokenCore's logger.
     *
     * This should only ever be used internally by BrokenCore-implemented classes
     * and loader-side implementations!
     */
    @JvmField
    @ApiStatus.Internal
    val LOGGER: Logger = LogManager.getLogger(BrokenCore::class.java)

    /**
     * Initialize the library.
     *
     * This is intended for internal use only and should only ever be called
     * by BrokenCore's loader-side implementations!
     */
    @ApiStatus.Internal
    fun init() {
        BCRegistries.init()
        DebugRegistries.init()
        forceInitializeClasses<ForceRuntimeInit>()
        forceInitDirectInterfaceInheritors<AnimationTreeEnum<*>>()
        BCConfigs.init()
        BCReg.reloadListener(ReloadListener)

        RegistryEvents.REGISTER_COMMANDS.on {
            BCCommands.register(dispatcher)
        }
    }

    /**
     * Tick all server-side functions of BrokenCore.
     *
     * This is intended for internal use only and should only ever be called
     * by BrokenCore's loader-side implementations!
     */
    @ApiStatus.Internal
    fun tick(server: MinecraftServer) {
        FakeTimeOfDay.tick()
        EventEngine.tick(server)
        StoryEvents.tick(server)
    }

    /**
     * Quickly create a [ResourceLocation] with BrokenCore's namespace (see [MOD_ID]).
     */
    @JvmStatic
    fun id(id: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, id)
}
