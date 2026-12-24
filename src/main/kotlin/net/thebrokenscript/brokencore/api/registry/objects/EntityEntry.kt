package net.thebrokenscript.brokencore.api.registry.objects

import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType

/**
 * An extension of the [RegistryEntry] class for [Entity] objects, adding various convenience methods.
 */
open class EntityEntry<T : Entity>(key: ResourceKey<EntityType<*>>) : RegistryEntry<EntityType<*>, EntityType<T>>(key)
// ignore the fact that there aren't any here yet :P
