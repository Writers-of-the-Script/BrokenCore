package net.thebrokenscript.brokencore.api.entity.base

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.AbstractArrow
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.entity.anim.GeckoAnimatedArrow
import net.thebrokenscript.brokencore.api.util.UwuManager
import software.bernie.geckolib.animatable.GeoAnimatable

abstract class UwuableArrow : GeckoAnimatedArrow,
    GeoAnimatable, Uwuable {
    constructor(type: EntityType<out AbstractArrow>, level: Level) : super(type, level) {
        if (UwuManager.shouldBeUwu()) {
            entityData.set(UWU, true)
        }
    }

    protected constructor(
        entityType: EntityType<out AbstractArrow>,
        x: Double,
        y: Double,
        z: Double,
        level: Level,
        pickupItemStack: ItemStack?,
        firedFromWeapon: ItemStack?
    ) : super(entityType, x, y, z, level, pickupItemStack, firedFromWeapon) {
        if (UwuManager.shouldBeUwu()) {
            entityData.set(UWU, true)
        }
    }

    protected constructor(
        entityType: EntityType<out AbstractArrow>,
        owner: LivingEntity,
        level: Level,
        pickupItemStack: ItemStack?,
        firedFromWeapon: ItemStack?
    ) : super(entityType, owner, level, pickupItemStack, firedFromWeapon) {
        if (UwuManager.shouldBeUwu()) {
            entityData.set(UWU, true)
        }
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(UWU, false)
    }

    override fun addAdditionalSaveData(compound: CompoundTag) {
        compound.putBoolean("uwu", entityData.get(UWU))
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        if (compound.contains("uwu")) entityData.set(UWU, compound.getBoolean("uwu"))
    }

    override val isUwu: Boolean get() = entityData.get(UWU)

    companion object {
        val UWU: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(UwuableArrow::class.java, EntityDataSerializers.BOOLEAN)
    }
}
