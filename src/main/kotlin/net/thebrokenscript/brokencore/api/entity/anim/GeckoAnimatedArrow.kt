package net.thebrokenscript.brokencore.api.entity.anim

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.AbstractArrow
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.entity.base.BaseArrow
import software.bernie.geckolib.animatable.GeoEntity
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.animation.AnimatableManager
import software.bernie.geckolib.util.GeckoLibUtil

abstract class GeckoAnimatedArrow : BaseArrow, GeoEntity {
    protected constructor(entityType: EntityType<out AbstractArrow>, level: Level) : super(entityType, level)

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

    private val cache = GeckoLibUtil.createInstanceCache(this)

    override fun getAnimatableInstanceCache(): AnimatableInstanceCache = this.cache
    abstract override fun registerControllers(reg: AnimatableManager.ControllerRegistrar)
}
