package net.thebrokenscript.brokencore.impl.debug

import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.thebrokenscript.brokencore.api.platform.PlatformRegistries
import net.thebrokenscript.brokencore.impl.BrokenCore
import net.thebrokenscript.brokencore.impl.ForceRuntimeInit
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription
import org.jetbrains.annotations.ApiStatus

@ForceRuntimeInit
object DebugRegistries {
    @JvmField
    val DEBUG_SUBSCRIPTION_KEY: ResourceKey<Registry<DebugSubscription<*>>> =
        ResourceKey.createRegistryKey(BrokenCore.id("debug_subscription"))

    @JvmField
    val DEBUG_SUBSCRIPTION: Registry<DebugSubscription<*>> =
        PlatformRegistries.INSTANCE.createSyncedRegistry(DEBUG_SUBSCRIPTION_KEY)

    @ApiStatus.Internal
    @JvmStatic
    fun init() {
        DebugSubscriptions.bootstrap()
    }
}