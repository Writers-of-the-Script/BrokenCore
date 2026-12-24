package net.thebrokenscript.brokencore.api.datagen.data

import net.thebrokenscript.brokencore.api.registry.objects.TagObject

class TagManager : Iterable<TagObject<*>> {
    val tags = mutableListOf<TagObject<*>>()

    operator fun plusAssign(tag: TagObject<*>): Unit = run { this.tags.add(tag) }
    operator fun plusAssign(tags: Array<TagObject<*>>): Unit = run { this.tags.addAll(tags) }
    override fun iterator(): Iterator<TagObject<*>> = tags.iterator()

    fun isEmpty() = tags.isEmpty()
    fun isNotEmpty() = tags.isNotEmpty()
}
