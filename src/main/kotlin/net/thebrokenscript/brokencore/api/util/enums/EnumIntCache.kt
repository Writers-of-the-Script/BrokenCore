package net.thebrokenscript.brokencore.api.util.enums

import com.google.common.collect.ImmutableMap
import kotlin.reflect.KClass

object EnumIntCache {
    private val cachedValues = mutableMapOf<KClass<*>, Entry<*>>()

    inline fun <reified T> get(): ImmutableMap<Int, T> where T : Enum<T>, T : EnumInt = get(T::class)

    @Suppress("UNCHECKED_CAST")
    fun <T> get(clazz: KClass<T>): ImmutableMap<Int, T> where T : Enum<T>, T : EnumInt =
        (cachedValues.getOrPut(clazz) { newEntry(clazz) } as Entry<T>).values

    private class Entry<T>(val values: ImmutableMap<Int, T>) where T : Enum<T>, T : EnumInt

    private fun <T> newEntry(clazz: KClass<T>) where T : Enum<T>, T : EnumInt =
        Entry<T>(ImmutableMap.builder<Int, T>().apply {
            for (item in clazz.java.enumConstants) {
                put(item.value, item)
            }
        }.build())
}
