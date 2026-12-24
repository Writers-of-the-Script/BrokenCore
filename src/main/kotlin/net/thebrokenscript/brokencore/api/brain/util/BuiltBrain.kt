package net.thebrokenscript.brokencore.api.brain.util

import com.mojang.serialization.Dynamic
import net.minecraft.server.commands.SummonCommand
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.schedule.Activity
import net.thebrokenscript.brokencore.api.brain.dsl.UnbuiltActivity
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.impl.mixin.features.brain.BrainProviderInvoker

open class BuiltBrain<T: LivingEntity>(
    private val sensors: HashSet<SensorType<Sensor<T>>>,
    private val activities: HashMap<String, UnbuiltActivity<T>>,
    private val memories: HashSet<MemoryModuleType<*>>,
    private val defaultActivity: Activity?
) {
    internal val registered: Boolean = false

    /**
     * static initializer
     */
    @SideOnly(Side.SERVER) fun register() {
        if (PlatformUtil.isDataGen()) return
        memories.forEach {
            it.codec
        }
        sensors.forEach {
            it.create()
        }
        activities.forEach { (_, activity) ->
            activity.activity
        }
        defaultActivity!!.name
    }


    fun addTo(entity: LivingEntity) = addTo(entity.brain)
    fun addTo(brain: Brain<*>) {
        if (PlatformUtil.isDataGen()) return
        @Suppress("UNCHECKED_CAST") val entity = (brain as? Brain<T>)
            ?: throw IllegalArgumentException("Entity type does not match")
        brain.setDefaultActivity(defaultActivity)
        activities.forEach {
            it.value.addTo(brain)
        }
        brain.useDefaultActivity()
    }


    fun provider(): Brain.Provider<T> = BrainProviderInvoker.`bc$newProvider`(memories, sensors)



}