package net.thebrokenscript.brokencore.api.brain.util

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.schedule.Activity
import net.thebrokenscript.brokencore.api.brain.dsl.BrainFunctionProvider

class BrainSensor<T: LivingEntity>(
    scanRate: Int,
    val tickFunc: BrainFunctionProvider.(serverLevel: ServerLevel, entity: T) -> Unit,
    val requireFunc: () -> Set<MemoryModuleType<*>>,
    private val refMap: HashMap<String, Activity>
) : Sensor<T>(scanRate) {
    override fun doTick(p0: ServerLevel, p1: T) = tickFunc(BrainFunctionProvider(p1 to refMap), p0, p1)
    override fun requires() = requireFunc()
}