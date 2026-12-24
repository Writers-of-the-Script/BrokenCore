package net.thebrokenscript.brokencore.api.util

import kotlin.properties.ReadOnlyProperty
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

/**
 * A property delegate that allows a property to be set only once.
 * Once set, any further attempts to set the property will result in an exception.
 * The property can be read multiple times after being set.
 *
 * Example usage:
 * ```kotlin
 * var myProperty by OnceSet<String>()
 * try {
 *     println(myProperty) // Throws
 * } catch (e: IllegalStateException) {
 *     println(e.message) // "Property myProperty has not been set yet."
 * }
 *
 * myProperty = "Hello" // First set is allowed
 * println(myProperty) // Hello
 *
 * myProperty = "World" // Throws: "Cannot set finalized property myProperty"
 * ```
 */
class OnceSet<V, T> : ReadWriteProperty<V, T> {
    private object UNSET

    private var value: Any? = UNSET
    private var isSet = false
    private val lock = Any()

    override fun getValue(thisRef: V, property: KProperty<*>): T {
        if (value === UNSET) {
            synchronized(lock) {
                if (value === UNSET) {
                    error("Property ${property.name} has not been set yet.")
                }
            }
        }

        @Suppress("UNCHECKED_CAST")
        return value as T
    }

    override fun setValue(thisRef: V, property: KProperty<*>, value: T) {
        if (isSet) {
            error("Cannot set finalized property ${property.name}")
        }

        synchronized(lock) {
            if (!isSet) {
                isSet = true
            }
        }

        this.value = value
    }
}

fun <T> onceSet(): OnceSet<Any?, T> = OnceSet()

/**
 * A property delegate that always returns a constant value,
 * initialized at construction time.
 */
class ValProperty<T, V>(val value: V) : ReadOnlyProperty<T, V> {
    constructor(init: () -> V) : this(init())
    override fun getValue(thisRef: T, property: KProperty<*>): V = value
}

fun <T> valOf(v: T): ValProperty<Any?, T> = ValProperty(v)