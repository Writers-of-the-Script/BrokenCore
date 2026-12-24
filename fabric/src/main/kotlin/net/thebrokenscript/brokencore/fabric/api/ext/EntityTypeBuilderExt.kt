package net.thebrokenscript.brokencore.fabric.api.ext

import net.fabricmc.fabric.api.`object`.builder.v1.entity.FabricEntityType
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType

object EntityTypeBuilderExt {
    /**
     * Accessing this value will give an empty value! It does not give the current value in the builder!
     */
    var <T : Entity> EntityType.Builder<T>.receivesVelocityUpdates: Boolean
        get() = false
        set(value) = run { (this as? FabricEntityType.Builder<T>)?.alwaysUpdateVelocity(value) }
}