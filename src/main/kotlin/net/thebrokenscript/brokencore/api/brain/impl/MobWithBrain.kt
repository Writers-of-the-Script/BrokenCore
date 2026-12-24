package net.thebrokenscript.brokencore.api.brain.impl

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.brain.util.BuiltBrain

abstract class MobWithBrain(private val builtBrain: BuiltBrain<*>, entityType: EntityType<out Mob>, level: Level) : Mob(entityType, level) {
    override fun brainProvider() = builtBrain.provider()
    init {
        builtBrain.addTo(this)
    }
}