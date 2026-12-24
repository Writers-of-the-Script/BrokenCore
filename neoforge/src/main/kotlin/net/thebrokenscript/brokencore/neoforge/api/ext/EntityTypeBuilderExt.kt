package net.thebrokenscript.brokencore.neoforge.api.ext

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType

object EntityTypeBuilderExt {
    /**
     * Accessing this value will give an empty value! It does not give the current value in the builder!
     */
    var <T : Entity> EntityType.Builder<T>.receivesVelocityUpdates: Boolean
        get() = false
        set(value) = run { setShouldReceiveVelocityUpdates(value) }

    /**
     * Accessing this value will give an empty value! It does not give the current value in the builder!
     */
    var <T : Entity> EntityType.Builder<T>.trackingRange: Int
        get() = 0
        set(value) = run { setTrackingRange(value) }
}