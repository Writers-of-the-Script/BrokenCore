package net.thebrokenscript.brokencore.api.entity.base

import net.minecraft.core.BlockPos
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializer
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob.createMobAttributes
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.projectile.AbstractArrow
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.dsl.EntityDataDelegate
import net.thebrokenscript.brokencore.api.dsl.PersistentDataDelegate
import net.thebrokenscript.brokencore.api.dsl.isWithin
import net.thebrokenscript.brokencore.api.dsl.persistentData
import net.thebrokenscript.brokencore.api.dsl.queue

abstract class BaseArrow : AbstractArrow {
    constructor(entityType: EntityType<out AbstractArrow>, level: Level) : super(entityType, level)

    protected constructor(
        entityType: EntityType<out AbstractArrow>,
        x: Double,
        y: Double,
        z: Double,
        level: Level,
        pickupItemStack: ItemStack?,
        firedFromWeapon: ItemStack?
    ) : super(entityType, x, y, z, level, pickupItemStack, firedFromWeapon)

    protected constructor(
        entityType: EntityType<out AbstractArrow>,
        owner: LivingEntity,
        level: Level,
        pickupItemStack: ItemStack?,
        firedFromWeapon: ItemStack?
    ) : super(entityType, owner, level, pickupItemStack, firedFromWeapon)

    val onSurface get() = level().canSeeSkyFromBelowWater(blockPosition())
    val level: Level get() = level()
    val blockPos: BlockPos get() = blockPosition()
    val pos: Vec3 get() = position()
    val eyePos: Vec3 get() = getEyePosition(1.0f)
    val viewVector: Vec3 get() = getViewVector(1.0f)

    val isGrounded get() = onGround()
    val isMoving get() = deltaMovement.lengthSqr() > MOVEMENT_THRESHOLD_SQR

    fun Entity?.isWithin(dist: Number) = this.isWithin(this@BaseArrow.pos, dist)
    fun Entity?.isCloserThan(other: Entity) = this != null && this.distanceToSqr(pos) < other.distanceToSqr(pos)

    fun queueDiscard(ticks: Long) = this.queue.add(ticks, this::discard)

    override fun startRiding(vehicle: Entity, force: Boolean): Boolean = false

    fun onServerTick(block: (ServerLevel) -> Unit) {
        super.baseTick()
        (level as? ServerLevel)?.let(block)
    }

    fun persistentInt(name: String?) = PersistentDataDelegate(name, persistentData::getInt, persistentData::putInt)

    fun persistentDouble(name: String?) =
        PersistentDataDelegate(name, persistentData::getDouble, persistentData::putDouble)

    fun persistentFloat(name: String?) =
        PersistentDataDelegate(name, persistentData::getFloat, persistentData::putFloat)

    fun <T> entityData(acc: EntityDataAccessor<T>) = EntityDataDelegate(acc)

    interface BMC<E : BaseArrow>

    companion object {
        const val MOVEMENT_THRESHOLD = 0.05f
        const val MOVEMENT_THRESHOLD_SQR = MOVEMENT_THRESHOLD * MOVEMENT_THRESHOLD

        @JvmStatic
        protected fun attrs(block: AttributeSupplier.Builder.() -> Unit): AttributeSupplier.Builder =
            createMobAttributes().apply(block)

        // I officially LOVE context parameters!!
        @JvmStatic
        context(_: BMC<E>) protected inline fun <reified E : BaseArrow, T> data(ser: EntityDataSerializer<T>): EntityDataAccessor<T> =
            SynchedEntityData.defineId(E::class.java, ser)
    }
}
