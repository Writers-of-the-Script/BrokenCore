package net.thebrokenscript.brokencore.api.entity.base

import net.minecraft.nbt.CompoundTag
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.entity.anim.GeckoAnimatedMonster
import net.thebrokenscript.brokencore.api.util.UwuManager
import software.bernie.geckolib.animatable.GeoAnimatable

abstract class UwuableMonster(type: EntityType<out Monster>, level: Level) : GeckoAnimatedMonster(type, level),
    GeoAnimatable, Uwuable {
    init {
        if (UwuManager.shouldBeUwu()) {
            entityData.set(UWU, true)
        }
    }

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(UWU, false)
    }

    override fun addAdditionalSaveData(compound: CompoundTag) {
        super.addAdditionalSaveData(compound)
        compound.putBoolean("uwu", entityData.get(UWU))
    }

    override fun readAdditionalSaveData(compound: CompoundTag) {
        super.readAdditionalSaveData(compound)
        if (compound.contains("uwu")) entityData.set(UWU, compound.getBoolean("uwu"))
    }

    override val isUwu: Boolean get() = entityData.get(UWU)

    companion object {
        val UWU: EntityDataAccessor<Boolean> =
            SynchedEntityData.defineId(UwuableMonster::class.java, EntityDataSerializers.BOOLEAN)
    }
}
