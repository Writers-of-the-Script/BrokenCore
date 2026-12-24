package net.thebrokenscript.brokencore.api.util.data

/**
 * A [MutableMap] that has a [default] value constructor. Basically a cleaner shortcut
 * for using [computeIfAbsent] everywhere.
 */
open class DefaultedMap<T, E>(private val default: (T) -> E) : MutableMap<T, E> {
    private val inner = mutableMapOf<T, E>()

    override val size: Int get() = inner.size
    override val keys: MutableSet<T> get() = inner.keys
    override val values: MutableCollection<E> get() = inner.values
    override val entries: MutableSet<MutableMap.MutableEntry<T, E>> get() = inner.entries

    override fun put(key: T, value: E): E? = inner.put(key, value)
    override fun remove(key: T): E? = inner.remove(key)
    override fun putAll(from: Map<out T, E>) = inner.putAll(from)
    override fun clear() = inner.clear()
    override fun isEmpty(): Boolean = inner.isEmpty()
    override fun containsKey(key: T): Boolean = inner.containsKey(key)
    override fun containsValue(value: E): Boolean = inner.containsValue(value)

    override fun get(key: T): E {
        if (!containsKey(key)) this[key] = default(key)

        return inner[key]!!
    }

    fun tryGet(key: T): E? = inner[key]
}