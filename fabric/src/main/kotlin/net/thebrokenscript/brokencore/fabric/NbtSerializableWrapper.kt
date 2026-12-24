package net.thebrokenscript.brokencore.fabric

import io.github.fabricators_of_create.porting_lib.core.util.INBTSerializable
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.Tag
import net.thebrokenscript.brokencore.api.data.NbtSerializable

class NbtSerializableWrapper<T : NbtSerializable>(val inner: T) : INBTSerializable<Tag> {
    override fun serializeNBT(provider: HolderLookup.Provider): Tag = inner.serializeNbt(provider)
    override fun deserializeNBT(provider: HolderLookup.Provider, nbt: Tag) = inner.deserializeNbt(provider, nbt)
}