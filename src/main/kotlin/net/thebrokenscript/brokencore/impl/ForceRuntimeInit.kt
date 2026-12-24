package net.thebrokenscript.brokencore.impl

import org.jetbrains.annotations.ApiStatus

/**
 * Please don't use this, make your own annotation instead.
 * This is a marker to identify classes that should have their static constructors called when the mod first loads.
 *
 * @see [net.thebrokenscript.brokencore.api.util.reflect.ForceClassInitializer]
 */
@ApiStatus.Internal
internal annotation class ForceRuntimeInit
