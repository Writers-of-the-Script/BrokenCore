package net.thebrokenscript.brokencore.api.datagen.data

import compat.net.neoforged.neoforge.common.data.SoundDefinition
import net.minecraft.resources.ResourceLocation

class SoundManager : Iterable<MutableMap.MutableEntry<ResourceLocation, SoundDefinition>> {
    val sounds = mutableMapOf<ResourceLocation, SoundDefinition>()

    operator fun get(key: ResourceLocation): SoundDefinition? = sounds[key]
    operator fun set(key: ResourceLocation, value: SoundDefinition) = run { sounds[key] = value }
    operator fun plusAssign(pair: Array<Pair<ResourceLocation, SoundDefinition>>) = run { sounds.putAll(pair) }
    operator fun plusAssign(pair: Map<ResourceLocation, SoundDefinition>) = run { sounds.putAll(pair) }
    override fun iterator(): Iterator<MutableMap.MutableEntry<ResourceLocation, SoundDefinition>> = sounds.iterator()

    fun isEmpty() = sounds.isEmpty()
    fun isNotEmpty() = sounds.isNotEmpty()
}
