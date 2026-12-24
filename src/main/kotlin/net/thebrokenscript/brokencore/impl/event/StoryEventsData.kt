package net.thebrokenscript.brokencore.impl.event

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.level.saveddata.SavedData
import net.thebrokenscript.brokencore.api.dsl.getOptionalLong

class StoryEventsData @JvmOverloads constructor(
    var time: Long = 0
) : SavedData() {
    override fun save(tag: CompoundTag, registries: HolderLookup.Provider) = tag.apply {
        putLong("time", time)
    }

    companion object {
        const val NAME: String = $$"brokencore$storyEventsData"

        fun load(tag: CompoundTag, prov: HolderLookup.Provider) = StoryEventsData(tag.getOptionalLong("time") ?: 0L)

        @JvmField
        @Suppress("NULLABILITY_MISMATCH_BASED_ON_JAVA_ANNOTATIONS", "TYPE_MISMATCH_BASED_ON_JAVA_ANNOTATIONS")
        val FACTORY = Factory(::StoryEventsData, ::load, null)
    }
}