@file:JvmName("EntityTypeBuilderUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType

/**
 * Accessing this value will give an empty value! It does not give the current value in the builder!
 */
var <T : Entity> EntityType.Builder<T>.updateInterval: Int
    get() = 0
    set(value) = run { updateInterval(value) }

