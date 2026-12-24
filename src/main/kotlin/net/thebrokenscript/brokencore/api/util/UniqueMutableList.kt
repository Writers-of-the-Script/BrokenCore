package net.thebrokenscript.brokencore.api.util

import java.util.concurrent.CopyOnWriteArrayList

class UniqueMutableList<E> : CopyOnWriteArrayList<E>() {

    override fun add(element: E): Boolean = addIfAbsent(element)

    override fun add(index: Int, element: E) {
        if (!contains(element)) super.add(index, element)
    }

    override fun addAll(elements: Collection<E>): Boolean = addAllAbsent(elements) > 0

    override fun addAll(index: Int, elements: Collection<E>): Boolean {
        val fresh = elements.filter { !contains(it) }.distinct()
        return fresh.isNotEmpty() && super.addAll(index, fresh)
    }

    override fun set(index: Int, element: E): E {
        if (index < size && !contains(element)) super.set(index, element)
        return element
    }
}