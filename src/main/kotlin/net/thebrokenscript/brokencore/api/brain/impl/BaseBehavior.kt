package net.thebrokenscript.brokencore.api.brain.impl

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.sensing.Sensor
import net.thebrokenscript.brokencore.api.brain.dsl.BrainBuilder

abstract class BaseBehavior<T: LivingEntity>(entryCondition: Map<MemoryModuleType<*>, MemoryStatus>, minDuration: Int, maxDuration: Int) : Behavior<T>(entryCondition, minDuration, maxDuration) {
    abstract fun register()
}