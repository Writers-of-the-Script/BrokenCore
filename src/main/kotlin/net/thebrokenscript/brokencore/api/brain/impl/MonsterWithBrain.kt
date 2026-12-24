package net.thebrokenscript.brokencore.api.brain.impl

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.brain.util.BuiltBrain

abstract class MonsterWithBrain(private val builtBrain: BuiltBrain<*>, entityType: EntityType<out Monster>, level: Level) : Monster(entityType, level) {
    override fun brainProvider(): Brain.Provider<out LivingEntity> {
        return builtBrain.provider()
    }
    init {
        builtBrain.addTo(this)
    }

}