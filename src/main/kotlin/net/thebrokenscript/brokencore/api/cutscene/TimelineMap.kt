package net.thebrokenscript.brokencore.api.cutscene

import java.util.*

/**
 * A timeline/map hybrid.
 * It stores a tick counter as a key, and an object as the value.
 */
@Suppress("PARAMETER_NAME_CHANGED_ON_OVERRIDE")
class Timeline : MutableMap<Int, UUID> {
    private var map: MutableMap<Int, UUID> = mutableMapOf()
    private var reverseMap: MutableMap<UUID, Int> = mutableMapOf()
    private var times = sortedSetOf<Int>() // secondary cache for faster lookups

    var duration = 0
        private set

    override val size get() = map.size
    override val keys get() = map.keys
    override val values get() = map.values
    override val entries get() = map.entries
    override fun isEmpty(): Boolean = map.isEmpty()

    fun serialize(): Map<Int, UUID> = map.toMap()

    override fun put(time: Int, value: UUID): UUID? = set(time, value)

    override fun putAll(from: Map<out Int, UUID>) {
        for ((k, v) in from) {
            put(k, v)
        }
    }

    override fun containsKey(key: Int) = map.containsKey(key)
    override fun containsValue(value: UUID) = map.containsValue(value)

    fun putAll(from: Timeline) = putAll(from.map)

    /**
     * Append an item to the end of the timeline, returning its position.
     */
    fun append(value: UUID): Int {
        val time = duration + 1
        set(time, value)
        return time
    }

    operator fun set(time: Int, value: UUID): UUID? {
        val prev = map[time]

        map[time] = value
        reverseMap[value] = time
        times.add(time)
        duration = times.last

        return prev
    }

    override operator fun get(time: Int): UUID? = map[time]

    override fun remove(time: Int): UUID? {
        times.remove(time)
        duration = if (times.isNotEmpty()) times.last else 0

        return map.remove(time).also(reverseMap::remove)
    }

    override fun clear() {
        times.clear()
        duration = 0
        map.clear()
        reverseMap.clear()
    }

    fun getKey(value: UUID) = reverseMap[value]

    /**
     * Returns the item before and the item after a timestamp.
     * If there is an item at the provided timestamp, it will be the "before" item.
     * If the time is above the max time, `null` is returned.
     * If there is no element before or after the time, its respective item in the pair will be `null`.
     */
    fun getPair(time: Float): Pair<Pair<Int, UUID>?, Pair<Int, UUID>?>? {
        if (time > duration.toFloat()) return null

        var before: UUID? = null
        var after: UUID? = null

        // find the "before" item
        var beforeIdx = -1
        var afterIdx = -1

        for (key in times) {
            if (key.toFloat() <= time) beforeIdx = key
            else {
                afterIdx = key
                break
            }
        }

        if (beforeIdx != -1) before = map[beforeIdx]
        if (afterIdx != -1) after = map[afterIdx]

        return before?.let { beforeIdx to it } to after?.let { afterIdx to it }
    }

    companion object {
        fun deserialize(map: Map<Int, UUID>) = Timeline().apply {
            for ((k, v) in map) {
                this[k] = v
            }
        }
    }
}
