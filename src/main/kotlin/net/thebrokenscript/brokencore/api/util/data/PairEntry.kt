package net.thebrokenscript.brokencore.api.util.data

@JvmInline
value class PairEntry<K, V>(val entry: Pair<K, V>) : Map.Entry<K, V> {
    constructor(key: K, value: V) : this(key to value)
    override val key inline get() = entry.first
    override val value inline get() = entry.second
}