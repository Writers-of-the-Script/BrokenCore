package net.thebrokenscript.brokencore.impl.event.engine

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.saveddata.SavedData
import net.thebrokenscript.brokencore.api.dsl.getOptionalInt
import net.thebrokenscript.brokencore.api.event.RandomEvent
import net.thebrokenscript.brokencore.api.registry.BCRegistries
import net.thebrokenscript.brokencore.api.util.data.DefaultedMap

class EventWeightTracker @JvmOverloads constructor(
    /**
     * The tracked instance weights of all events.
     */
    private val instWeights: DefaultedMap<ResourceKey<RandomEvent>, Int> = DefaultedMap { 1 }
) : SavedData() {
    /**
     * The event weight cache: tracks the total weight, given by this formula:
     *
     * ```kt
     * event.value.weight * instWeights[event.key]
     * ```
     */
    private val weightCache = DefaultedMap<ResourceKey<RandomEvent>, Float> { 0f }

//    /**
//     * The total weight of all events.
//     */
//    private var totalWeightCache: Float = 0f

    /**
     * Get the weight of the given event, clamping it to a minimum of 1.
     */
    private fun instWeight(key: ResourceKey<RandomEvent>): Int = instWeights[key].let {
        if (it <= 0) {
            instWeights[key] = 1
            setDirty()
            1
        } else {
            it
        }
    }

    /**
     * Cache the weight of the given event.
     */
    private fun cacheWeight(key: ResourceKey<RandomEvent>, event: RandomEvent): Float =
        (event.weight.coerceAtLeast(0f) * (1f / instWeight(key))).also {
            weightCache[key] = it
        }

    /**
     * Get the weight of the given event.
     */
    fun getWeight(event: Map.Entry<ResourceKey<RandomEvent>, RandomEvent>) =
        weightCache.tryGet(event.key) ?: cacheWeight(event.key, event.value)

    fun totalWeight(events: Collection<Map.Entry<ResourceKey<RandomEvent>, RandomEvent>>): Float {
        var sum = 0f
        for ((key, value) in events) {
            sum += weightCache.tryGet(key) ?: cacheWeight(key, value)
        }
        return sum
    }

    private fun decayAll() {
        for (k in instWeights.keys.toList()) {
            instWeights[k] = (instWeights[k] / 2).coerceAtLeast(1)
        }
        weightCache.clear()
        setDirty()
    }

    fun incWeight(event: Map.Entry<ResourceKey<RandomEvent>, RandomEvent>) {
        instWeights[event.key] += 1

        if (instWeights[event.key] >= MAX_INST_WEIGHT) {
            decayAll()
        } else {
            cacheWeight(event.key, event.value)
        }

        setDirty()
    }

    override fun save(tag: CompoundTag, prov: HolderLookup.Provider): CompoundTag {
        for ([k, v] in instWeights) {
            tag.putInt(k.location().toString(), v)
        }

        return tag
    }

    companion object {
        @JvmField
        @Suppress("TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
        val FACTORY: Factory<EventWeightTracker> = Factory(::EventWeightTracker, ::read, null)

        private fun read(tag: CompoundTag, @Suppress("unused") prov: HolderLookup.Provider): EventWeightTracker {
            val instWeights = DefaultedMap<ResourceKey<RandomEvent>, Int> { 1 }

            for (k in tag.allKeys) {
                // This is lossy, so it's more robust
                val loc = ResourceLocation.tryParse(k) ?: continue
                val key = ResourceKey.create(BCRegistries.EVENTS_KEY, loc)
                val value = tag.getOptionalInt(k) ?: continue

                instWeights[key] = value
            }

            return EventWeightTracker(instWeights)
        }

        private const val MAX_INST_WEIGHT = 20
    }
}