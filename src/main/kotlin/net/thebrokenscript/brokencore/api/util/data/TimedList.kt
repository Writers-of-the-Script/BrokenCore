package net.thebrokenscript.brokencore.api.util.data

class TimedList<T> : Iterable<T> {
    private val lifespanList = mutableListOf<Int>()
    private val list = mutableListOf<T>()
    val size get() = list.size
    fun isEmpty() = size == 0

    fun contains(element: T): Boolean = list.find { it== element } != null

    override operator fun iterator() = object : Iterator<T> {
        private var i = 0
        override fun next() = list[i++]
        override fun hasNext() = i < size
    }

    fun add(element: T, lifespan: Int) {
        list.add(element)
        lifespanList.add(lifespan)
    }

    fun remove(element: T): Boolean {
        val index = list.indexOf(element)
        if (index == -1 || index >= size) return false
        removeAt(index)
        return true
    }

    fun removeAt(index: Int): T? {
        if (index !in 0..<size) return null
        lifespanList.removeAt(index)
        return list.removeAt(index)
    }

    operator fun get(index: Int) = list.getOrNull(index)

    fun clear() {
        list.clear()
        lifespanList.clear()
    }

    fun tick() {
        val toRemove = mutableListOf<Int>()
        repeat(size) {
            if (lifespanList[it] == 0) toRemove.add(it)
            else lifespanList[it] -= 1
        }
        toRemove.forEach { removeAt(it) }
    }

    fun containsAll(elements: Collection<T>) = list.containsAll(elements)
}