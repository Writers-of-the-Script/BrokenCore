package net.thebrokenscript.brokencore.api.data

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.Tag

interface NbtSerializable {
    fun serializeNbt(provider: HolderLookup.Provider): Tag
    fun deserializeNbt(provider: HolderLookup.Provider, tag: Tag)
}