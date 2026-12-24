package net.thebrokenscript.brokencore.api.util.data


/**
 * Effectively an array that has shifting capabilities
 */
@Suppress("UNCHECKED_CAST")
@JvmInline
value class Chain<T> private constructor(private val array: Array<Any?>) : List<T?> {
    override val size get() = array.size

    init {
        if (size < 2) throw IllegalArgumentException("Chains must have a size of at least 2")
    }
    @Suppress("unused") constructor(size: Int) : this(arrayOfNulls<Any?>(size))

    override operator fun get(index: Int): T? = array[index] as T?

    /**
     * Shifts chain to the right the last entry is discarded, first entry becomes [v]
     */
    @JvmOverloads
    fun push(v: T? = null) {
        System.arraycopy(array, 0, array, 1, size - 1)
        array[0] = v
    }

    /**
     * Shifts chain to the left the first entry is discarded, last entry becomes [v].
     */
    @JvmOverloads
    fun pull(v: T? = null) {
        System.arraycopy(array, 1, array, 0, size - 1)
        array[size - 1] = v
    }
    //region Boilerplate
    override fun isEmpty() = array.find {it != null} != null
    override fun contains(element: T?) = array.contains(element)
    override fun indexOf(element: T?): Int = array.indexOf(element)
    override fun lastIndexOf(element: T?) = array.lastIndexOf(element)
    override fun listIterator(): ListIterator<T?> = Iter(this)
    override fun listIterator(index: Int): ListIterator<T?> = Iter(this, index)
    override fun subList(fromIndex: Int, toIndex: Int) = array.toList().subList(fromIndex, toIndex) as List<T?>
    operator fun set(i: Int, v: T) {array[i] = v}
    override fun containsAll(elements: Collection<T?>) = array.toList().containsAll(elements)
    override operator fun iterator(): Iterator<T?> = Iter(this)
    private class Iter<T>(val chain: Chain<T>, private var i: Int = 0) : ListIterator<T?> {
        private val copy = chain.array.copyOf()
        @Suppress("UNCHECKED_CAST")
        override fun next(): T? = copy[i++] as T?
        override fun hasNext() = i < chain.size
        override fun hasPrevious() = i > 0
        override fun previous() = copy[i - 1] as T?
        override fun nextIndex() = i + 1
        override fun previousIndex() = i - 1
    }
    //endregion
}