package net.thebrokenscript.brokencore.api.util.data

import com.google.common.collect.ImmutableList
import com.google.common.collect.Iterators
import net.minecraft.util.ClassInstanceMultiMap
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap
import java.util.concurrent.CopyOnWriteArrayList

/**
 * An extension of the [ClassInstanceMultiMap] that's backed by a [ConcurrentMap] and a synchronized list,
 * enabling thread-safety when updating or querying objects.
 *
 * It implements its own logic for everything, but still extends [ClassInstanceMultiMap] to allow it to be
 * an easy drop-in replacement.
 */
@Suppress("WRONG_TYPE_FOR_JAVA_OVERRIDE")
class ConcurrentClassInstanceMultiMap<T>(private val baseClass: Class<T>) : ClassInstanceMultiMap<T>(baseClass) {
    private val byClass: ConcurrentMap<Class<*>, MutableList<T>> = ConcurrentHashMap()
    private val allInstances: MutableList<T> = CopyOnWriteArrayList()
    private val lock = Any()

    init {
        byClass[baseClass] = allInstances
    }

    override fun add(value: T): Boolean = synchronized(lock) {
        var flag = false

        for (entry in byClass.entries) {
            if (entry.key.isInstance(value)) {
                flag = flag or entry.value.add(value)
            }
        }

        flag
    }

    override fun remove(key: T): Boolean = synchronized(lock) {
        var flag = false

        for ([key1, value] in byClass) {
            if (key1.isInstance(key)) {
                flag = flag or value.remove(key)
            }
        }

        flag
    }

    override fun contains(key: T) = key?.let { find(it.javaClass).contains(key) } ?: false

    @Suppress("UNCHECKED_CAST")
    override fun <S> find(type: Class<S>): Collection<S> {
        require(type.isInterface || baseClass.isAssignableFrom(type)) { "Don't know how to search for $type" }

        byClass[type]?.let { return Collections.unmodifiableCollection(it as MutableList<S>) }

        val list = synchronized(lock) {
            byClass[type]?.let { return@synchronized it }

            val new: MutableList<T> = CopyOnWriteArrayList()

            allInstances.filterTo(new, type::isInstance)
            byClass[type] = new
            new
        }

        return Collections.unmodifiableCollection(list as MutableList<S>)
    }

    override fun iterator(): MutableIterator<T> {
        return if (allInstances.isEmpty()) Collections.emptyIterator()
        else Iterators.unmodifiableIterator(allInstances.iterator())
    }

    override fun getAllInstances(): List<T> = ImmutableList.copyOf(allInstances)

    override val size get() = allInstances.size
}

