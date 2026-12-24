@file:JvmName("ResourceUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.DefaultedRegistry
import net.minecraft.core.MappedRegistry
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.mixin.features.brain.RegistryAccessor
import kotlin.text.removePrefix
import kotlin.text.removeSuffix

@Suppress("UNCHECKED_CAST") @SideOnly(Side.SERVER) fun <T> ResourceKey<T>.actualRegistry() = BuiltInRegistries.REGISTRY.get(registry()) as Registry<T>

@SideOnly(Side.SERVER) fun <T> DefaultedRegistry<T>.createKey(location: ResourceLocation): ResourceKey<T> = ResourceKey.create(key(), location)
@SideOnly(Side.SERVER) fun <T> DefaultedRegistry<T>.getOrNull(location: ResourceLocation) = get(createKey(location))
@SideOnly(Side.SERVER) fun <T> MappedRegistry<T>.isFrozen() = (this as RegistryAccessor).`bc$isFrozen`()

fun ResourceLocation.removeSuffix(suffix: String): ResourceLocation = withPath(path.removeSuffix(suffix))
fun ResourceLocation.removePrefix(prefix: String): ResourceLocation = withPath(path.removePrefix(prefix))
