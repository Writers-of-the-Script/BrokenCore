package net.thebrokenscript.brokencore.api.datagen.data

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent

class LangManager : Iterable<MutableMap.MutableEntry<String, String>> {
    private val entries = mutableMapOf<String, String>()

    operator fun get(key: String): MutableComponent? = entries[key]?.let { Component.literal(it) }
    fun getString(key: String): MutableComponent? = entries[key]?.let { Component.literal(it) }

    operator fun set(key: String, value: String): MutableComponent {
        entries[key] = value

        return Component.translatable(key)
    }

    operator fun plusAssign(pair: Array<Pair<String, String>>) {
        entries.putAll(pair)
    }

    operator fun plusAssign(pair: Map<String, String>) {
        entries.putAll(pair)
    }

    override fun iterator(): Iterator<MutableMap.MutableEntry<String, String>> = entries.iterator()

    fun isEmpty() = entries.isEmpty()
    fun isNotEmpty() = entries.isNotEmpty()
}
