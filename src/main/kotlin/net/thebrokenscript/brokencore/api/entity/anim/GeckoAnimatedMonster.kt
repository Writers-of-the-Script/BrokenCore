package net.thebrokenscript.brokencore.api.entity.anim

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.entity.base.BaseMonster
import software.bernie.geckolib.animatable.GeoEntity
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache
import software.bernie.geckolib.animation.AnimatableManager
import software.bernie.geckolib.util.GeckoLibUtil

abstract class GeckoAnimatedMonster(entityType: EntityType<out Monster>, level: Level) : BaseMonster(entityType, level),
    GeoEntity {
    private val cache: AnimatableInstanceCache = GeckoLibUtil.createInstanceCache(this)

    override fun getAnimatableInstanceCache() = this.cache
    abstract override fun registerControllers(reg: AnimatableManager.ControllerRegistrar)
}
