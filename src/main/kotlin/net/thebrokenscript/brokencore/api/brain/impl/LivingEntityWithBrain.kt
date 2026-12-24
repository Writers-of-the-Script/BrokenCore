package net.thebrokenscript.brokencore.api.brain.impl

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.brain.util.BuiltBrain

abstract class LivingEntityWithBrain(private val builtBrain: BuiltBrain<LivingEntityWithBrain>, entityType: EntityType<out LivingEntity>, level: Level) : LivingEntity(entityType, level) {
    override fun brainProvider() = builtBrain.provider()
    init {
        builtBrain.addTo(this)
    }
}