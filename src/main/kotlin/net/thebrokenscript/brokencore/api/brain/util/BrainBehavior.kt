package net.thebrokenscript.brokencore.api.brain.util

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.schedule.Activity
import net.thebrokenscript.brokencore.api.brain.dsl.BrainFunctionProvider

class BrainBehavior<T: LivingEntity>(
    val runtimeRange: IntRange,
    entryCondition: Map<MemoryModuleType<*>, MemoryStatus>?,
    val startFunc: (BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Unit)? = null,
    val tickFunc: (BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Unit)? = null,
    val stopFunc: (BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Unit)? = null,
    val canStillUseFunc: (BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Boolean)? = null,
    val extraStartConditions: (BrainFunctionProvider.(level: ServerLevel, owner: T) -> Boolean)? = null,
    val refMap: Map<String, Activity>,
    val timedOutFunc: ((gameTime: Long) -> Boolean)? = null,
): Behavior<T>(entryCondition ?: emptyMap(), runtimeRange.first, runtimeRange.last) {
    override fun start(level: ServerLevel, entity: T, gameTime: Long) {
        if (startFunc != null) startFunc(BrainFunctionProvider(entity to refMap), level, entity, gameTime)
    }
    override fun stop(level: ServerLevel, entity: T, gameTime: Long) {
        if (stopFunc != null) stopFunc(BrainFunctionProvider(entity to refMap),level, entity, gameTime)
    }
    override fun tick(level: ServerLevel, entity: T, gameTime: Long) {
        if (tickFunc != null) tickFunc(BrainFunctionProvider(entity to refMap),level, entity, gameTime)
    }
    override fun canStillUse(level: ServerLevel, entity: T, gameTime: Long) =
        canStillUseFunc?.invoke(BrainFunctionProvider(entity to refMap),level, entity, gameTime) ?: true
    override fun checkExtraStartConditions(level: ServerLevel, owner: T) =
        extraStartConditions?.invoke(BrainFunctionProvider(owner to refMap), level, owner) ?: true
    override fun timedOut(gameTime: Long) =
        timedOutFunc?.invoke(gameTime) ?: super.timedOut(gameTime)
}