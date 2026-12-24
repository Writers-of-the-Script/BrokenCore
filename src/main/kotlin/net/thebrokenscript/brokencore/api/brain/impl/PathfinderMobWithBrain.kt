package net.thebrokenscript.brokencore.api.brain.impl

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.brain.util.BuiltBrain

abstract class PathfinderMobWithBrain(private val builtBrain: BuiltBrain<*>, entityType: EntityType<out Monster>, level: Level) : PathfinderMob(entityType, level) {
    override fun brainProvider() = builtBrain.provider()
    init {
        builtBrain.addTo(brain)
    }
}