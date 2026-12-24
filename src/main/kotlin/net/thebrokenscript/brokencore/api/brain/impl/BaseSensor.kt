package net.thebrokenscript.brokencore.api.brain.impl

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.sensing.Sensor
import net.thebrokenscript.brokencore.api.brain.util.BrainRegistryHelper

abstract class BaseSensor<T: LivingEntity>(scanTime: Int = 20) : Sensor<T>(scanTime) {

    abstract fun register()
}