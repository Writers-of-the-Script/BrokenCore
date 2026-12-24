package net.thebrokenscript.brokencore.api.media.sound.fx

import net.thebrokenscript.brokencore.api.media.sound.checkALError
import net.thebrokenscript.brokencore.impl.BrokenCore
import kotlin.reflect.KProperty

/**
 * A delegate for OpenAL-delegated properties.
 */
class PropDelegate<T>(
    /**
     * The function to retrieve the property value.
     */
    private val getter: (effect: Int, param: Int) -> T,

    /**
     * The function to set the property value.
     */
    private val setter: (effect: Int, param: Int, value: T) -> Unit,

    /**
     * A function to retrieve the effect ID.
     */
    private val idGetter: () -> Int,

    /**
     * The property ID to delegate in OpenAL.
     */
    private val prop: Int,

    /**
     * A fallback value to use if the effect is not set up.
     */
    private val fallback: T,

    /**
     * An optional validator to check if the value is within limits.
     */
    private val validator: (T) -> Boolean = { true },
) {
    /**
     * Get the property value.
     */
    operator fun getValue(thisRef: Any?, property: KProperty<*>) =
        if (idGetter() != -1) getter(idGetter(), prop) else fallback

    /**
     * Set the property value.
     */
    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
        if (idGetter() != -1) {
            if (!validator(value)) BrokenCore.LOGGER.warn("Potentially invalid value for property $prop: $value")

            setter(idGetter(), prop, value)
            checkALError()
        }
    }
}