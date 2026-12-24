package net.thebrokenscript.brokencore.api.brain.util

import com.mojang.serialization.Codec
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.schedule.Activity
import net.thebrokenscript.brokencore.api.dsl.getOrNull
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.impl.mixin.features.brain.ActivityInvoker
import net.thebrokenscript.brokencore.impl.mixin.features.brain.SensorTypeInvoker
import java.util.*

object BrainRegistryHelper {

    @Suppress("UNCHECKED_CAST")
    fun <T : LivingEntity> registerSensor(name: ResourceLocation, sensor: Sensor<T>): SensorType<Sensor<T>> {
        return if (PlatformUtil.isDataGen()) SensorTypeInvoker.`bc$newType` { sensor } else {

            (BuiltInRegistries.SENSOR_TYPE.getOrNull(name) ?: run {
                Registry.register(
                    BuiltInRegistries.SENSOR_TYPE,
                    name,
                    SensorTypeInvoker.`bc$newType` { sensor }
                )
            }) as SensorType<Sensor<T>>
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> registerMemory(name: ResourceLocation, codec: Codec<T>): MemoryModuleType<T> {
        val key = BuiltInRegistries.MEMORY_MODULE_TYPE
        return (key.getOrNull(name) ?: if (PlatformUtil.isDataGen())
            MemoryModuleType(Optional.of(codec))
        else Registry.register(
            key,
            name,
            MemoryModuleType(Optional.of(codec))
        )) as MemoryModuleType<T>
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> registerMemory(name: ResourceLocation, memoryModuleType: MemoryModuleType<T>): MemoryModuleType<T> {
        val key = BuiltInRegistries.MEMORY_MODULE_TYPE

        return (BuiltInRegistries.MEMORY_MODULE_TYPE.getOrNull(name) ?: Registry.register(
            key,
            name,
            memoryModuleType
        )) as MemoryModuleType<T>
    }

    fun registerActivity(name: ResourceLocation): Activity {
        return BuiltInRegistries.ACTIVITY.get(name)
            ?: if (PlatformUtil.isDataGen()) ActivityInvoker.`bc$newActivity`("${name.namespace}:${name.path}")
            else Activity.register("${name.namespace}:${name.path}")
    }

}