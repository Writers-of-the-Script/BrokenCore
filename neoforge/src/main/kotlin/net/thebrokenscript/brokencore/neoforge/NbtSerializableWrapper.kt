package net.thebrokenscript.brokencore.neoforge

import net.minecraft.core.HolderLookup
import net.minecraft.nbt.Tag
import net.neoforged.neoforge.common.util.INBTSerializable
import net.thebrokenscript.brokencore.api.data.NbtSerializable

class NbtSerializableWrapper<T : NbtSerializable>(val inner: T) : INBTSerializable<Tag>, NbtSerializable {
    override fun serializeNBT(provider: HolderLookup.Provider): Tag = inner.serializeNbt(provider)
    override fun deserializeNBT(provider: HolderLookup.Provider, nbt: Tag) = inner.deserializeNbt(provider, nbt)
    override fun serializeNbt(provider: HolderLookup.Provider) = serializeNBT(provider)
    override fun deserializeNbt(provider: HolderLookup.Provider, tag: Tag) = deserializeNBT(provider, tag)
}