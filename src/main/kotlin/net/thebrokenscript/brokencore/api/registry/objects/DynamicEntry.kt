package net.thebrokenscript.brokencore.api.registry.objects

import net.minecraft.core.Holder
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.Level

class DynamicEntry<T : Any>(val key: ResourceKey<T>) {
    val id: ResourceLocation get() = key.location()

    fun holder(access: RegistryAccess): Holder.Reference<T> =
        access.registryOrThrow(key.registryKey()).getHolderOrThrow(key)

    fun value(access: RegistryAccess): T = holder(access).value()

    fun holder(level: Level): Holder.Reference<T> = holder(level.registryAccess())

    fun value(level: Level): T = value(level.registryAccess())

    override fun toString() = "DynamicEntry{$key}"
    override fun hashCode() = key.hashCode()
    override fun equals(other: Any?) = other is DynamicEntry<*> && other.key == key
}