package net.thebrokenscript.brokencore.api.media.sound

import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.api.media.sound.fx.AudioEffect

/**
 * A simple holder class for an [AudioEffect]. Useful for a nice DSL for creating effect instances.
 */
@SideOnly(Side.CLIENT)
open class AudioEffectHolder<T : AudioEffect<T>>(val id: ResourceLocation, private val ctor: () -> T) {
    /**
     * Create a new instance of the effect.
     */
    open fun create(cb: T.() -> Unit): T = ctor().apply {
        callbacks.add(cb)
    }

    /**
     * Create a new instance of the effect.
     */
    open fun create(cb: T.() -> Unit, filterCb: T.() -> Unit): T = ctor().apply {
        callbacks.add(cb)
        filterCallbacks.add(filterCb)
    }
}
