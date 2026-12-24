package net.thebrokenscript.brokencore.impl.gravity

import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.Entity
import org.joml.Vector3f

object GravityData {
    @JvmField
    val DATA_CUSTOM_GRAVITY_DIR: EntityDataAccessor<Vector3f> =
        SynchedEntityData.defineId(Entity::class.java, EntityDataSerializers.VECTOR3)

    /**
     * Force the JVM to load the class.
     */
    @JvmStatic
    fun init() {
    }
}