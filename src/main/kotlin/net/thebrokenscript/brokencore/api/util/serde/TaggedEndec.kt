package net.thebrokenscript.brokencore.api.util.serde

import io.wispforest.endec.*

/**
 * An [Endec] that deserializes objects inheriting type [B] with different [Endec]s based on their tag (a string key).
 */
class TaggedEndec<B : Tagged> : StructEndec<B> {
    private val endecs: MutableMap<String, Endec<B>> = mutableMapOf()

    @Suppress("UNCHECKED_CAST")
    fun <V : B> register(tag: String, endec: Endec<V>): TaggedEndec<B> = apply {
        endecs[tag] = endec as Endec<B>
    }

    override fun encodeStruct(
        ctx: SerializationContext, serializer: Serializer<*>, struct: Serializer.Struct, value: B
    ) {
        val tag = value.tag
        val endec = checkNotNull(endecs[tag]) { "No endec registered for tag ${tag}!" }

        struct.field("type", ctx, Endec.STRING, tag)
        struct.field("value", ctx, endec, value)
    }

    override fun decodeStruct(
        ctx: SerializationContext, deserializer: Deserializer<*>, struct: Deserializer.Struct
    ): B? {
        val tag = checkNotNull(struct.field("type", ctx, Endec.STRING)) { "Could not read field \"type\" from data!" }
        val endec = checkNotNull(endecs[tag]) { "No endec registered for tag ${tag}!" }

        return struct.field("value", ctx, endec)
    }
}