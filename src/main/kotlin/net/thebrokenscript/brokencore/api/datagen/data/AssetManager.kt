package net.thebrokenscript.brokencore.api.datagen.data

import com.google.gson.JsonElement

open class AssetManager : Iterable<MutableMap.MutableEntry<String, JsonElement>> {
    val files = mutableMapOf<String, JsonElement>()

    operator fun get(key: String): JsonElement? = files[key]
    operator fun set(key: String, value: JsonElement) = run { files[key] = value }
    operator fun plusAssign(pair: Array<Pair<String, JsonElement>>) = run { files.putAll(pair) }
    operator fun plusAssign(pair: Map<String, JsonElement>) = run { files.putAll(pair) }
    override fun iterator(): Iterator<MutableMap.MutableEntry<String, JsonElement>> = files.iterator()

    fun isEmpty() = files.isEmpty()
    fun isNotEmpty() = files.isNotEmpty()
}
