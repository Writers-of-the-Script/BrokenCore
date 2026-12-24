@file:JvmName("CollectionUtil")

package net.thebrokenscript.brokencore.api.dsl

import kotlin.reflect.KClass

fun <K, V, T> Map<K, V>.compileEach(consumer: (Map.Entry<K, V>) -> T): List<T> {
    val list = mutableListOf<T>()
    forEach { list.add(consumer(it)) }
    return list.toList()
}

fun <T> Collection<T>.containsAny(collection: Collection<T>): Boolean {
    var passed = false
    collection.forEach {
        if (contains(it)) {
            passed = true
            return@forEach
        }
    }
    return passed
}

infix fun <T> List<T>.until(v: T) = slice(0..indexOf(v).let { if (it == -1) size - 1 else it})
infix fun <T> List<T>.until(func: (entry: T) -> Boolean) =
    slice(0..indexOfFirst { func(it) }.let { if (it == -1) size - 1 else it})
@Suppress("UNCHECKED_CAST")
infix fun <T : Any> Collection<*>.of(type: KClass<T>): List<T> = buildList {
    this@of.forEach {
        if (it != null && type.java.isAssignableFrom(it::class.java)) add(it as T)
    }
}