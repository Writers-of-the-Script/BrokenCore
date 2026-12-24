package net.thebrokenscript.brokencore.api.brain.impl

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.api.brain.util.BuiltBrain

abstract class AnimalWithBrain(private val builtBrain: BuiltBrain<*>, level: Level, entityType: EntityType<out Animal>) : Animal(
    entityType,
    level
) {
    override fun brainProvider() = builtBrain.provider()
    init {
        builtBrain.addTo(this)
    }

}