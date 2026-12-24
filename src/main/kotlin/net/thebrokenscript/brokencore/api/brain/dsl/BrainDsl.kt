package net.thebrokenscript.brokencore.api.brain.dsl

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import com.google.common.collect.ImmutableSet
import com.mojang.serialization.Codec
import net.minecraft.core.MappedRegistry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.api.brain.impl.BaseBehavior
import net.thebrokenscript.brokencore.api.brain.impl.BaseSensor
import net.thebrokenscript.brokencore.api.brain.sensors.LineOfSightSensor
import net.thebrokenscript.brokencore.api.brain.util.BrainBehavior
import net.thebrokenscript.brokencore.api.brain.util.BrainRegistryHelper
import net.thebrokenscript.brokencore.api.brain.util.BrainSensor
import net.thebrokenscript.brokencore.api.brain.util.BuiltBrain
import net.thebrokenscript.brokencore.api.dsl.isFrozen
import net.thebrokenscript.brokencore.api.platform.PlatformUtil
import com.mojang.datafixers.util.Pair as MojPair

@DslMarker
@Target(AnnotationTarget.CLASS, AnnotationTarget.TYPE)
private annotation class BrainBuilderMarker


/**
 * Defines a brain.
 *
 * To add this to an entity add this code to its class.
 *
 * ```kotlin
 * // make sure to add the entity class to the Brain.Provider<>
 * override fun brainProvider(): Brain.Provider<> {
 *     return ai.provider()
 * }
 *
 * override fun makeBrain(dynamic: Dynamic<*>): Brain<*> {
 *     val brain = super.makeBrain(dynamic)
 *     ai.addTo(brain)
 *     return brain
 * }
 *```
 * Make sure to put this in a tick function somewhere if you want the logic to run.
 * ```kotlin
 *             // not actually unsafe, generics can be odd
 *             @Suppress("UNCHECKED_CAST") val brain = brain as Brain<LivingEntity>
 *             brain.tick(level, this)
 *```
 */

@BrainBuilderMarker
class BrainBuilder<T : LivingEntity>(
    @Suppress("unused") ctorDifferentiator: Boolean = false
) {
    private val behaviors = hashSetOf<Behavior<*>>()
    private val memories = hashSetOf<MemoryModuleType<*>>()
    private val activities = hashMapOf<String, UnbuiltActivity<T>>()
    private val refMap = hashMapOf<String, Activity>()
    private val sensors = hashSetOf<SensorType<Sensor<T>>>()
    private val sensorsToRegister = hashSetOf<Sensor<T>>()
    private var defaultActivity: @BrainBuilderMarker Activity? = null
        @JvmName("defaultActivitySetter") set(v) {
            if (field == null) field = v
            else throw RuntimeException("Default activity already set")
        }

    init {
        val mem = BuiltInRegistries.MEMORY_MODULE_TYPE
        val activity = BuiltInRegistries.ACTIVITY
        val sensor = BuiltInRegistries.SENSOR_TYPE
        if (mem is MappedRegistry<*> && activity is MappedRegistry<*> && sensor is MappedRegistry<*>) {
            if ((mem.isFrozen() || activity.isFrozen() || sensor.isFrozen()) && !PlatformUtil.isDataGen()) {
                throw IllegalStateException(
                    "Brain builders must be initialized during mod startup"
                )
            }
        }
    }

    /**
     * Registers a memory type.
     *
     * All types are global
     * and registering a type under the same name as another will cause issues
     * (example: referencing a memory type by name of "number" will provide an int in a brain that also
     * references "number" but expects a long. This does not include other mod's definitions so mod A can define "number"
     * with an int type and mod B can define "number" with a long type and no clashing will occur)
     *
     * example
     * ```kotlin
     * val memoryName = Codec.INT of ResourceLocation.parse("modid:memoryName")
     * ```
     */
    infix fun <A> Codec<A>.of(name: ResourceLocation): MemoryModuleType<A> {
        @Suppress("UNCHECKED_CAST")
        val memory = BrainRegistryHelper.registerMemory(name, this)
        memories.add(memory)
        return memory
    }

    fun memory(memory: MemoryModuleType<*>) = memories.add(memory)

    /**
     * Defines a behavior that runs a random amount of ticks between (inclusive) the range of [runtimeRange].
     *
     * Behavior functions include: tick, start, stop, canStillUse, timedOut, extraStartConditions,
     * and any function defined in [BrainFunctionProvider]
     *
     * tick is called every tick
     *
     * start is called when the behavior starts, and stop vice versa
     *
     * canStillUse decides whether this behavior can run next tick, if not defined it will always be true
     *
     * timedOut functions like canStillUse and takes priority over it but only provides gameTime,
     * by default it stops the current behavior after its runtime completes(runFromLightPos, isInLight)
     *
     * extraStartConditions allows for extra logic on whether this behavior is valid/can run.
     *
     * example
     * ```kotlin
     * val example = behavior {
     *     tick { level, owner, gameTime ->
     *        println(mem.get())
     *     }
     *     //...etc
     * }
     * ```
     */
    fun behavior(runtimeRange: IntRange, builder: @BrainBuilderMarker BehaviorBuilder<T>.() -> Unit): BrainBehavior<T> {
        val obj = BehaviorBuilder<T>(refMap, runtimeRange)
        builder(obj)
        val built = obj.build()
        behaviors.add(built)
        return built
    }

    fun behavior(behavior: Behavior<T>): Behavior<T> = behavior.also { behaviors.add(it) }

    /**
     * Defines a behavior that runs for [runtime] ticks.
     *
     * Behavior functions include: tick, start, stop, canStillUse, timedOut, extraStartConditions,
     * and any function defined in [BrainFunctionProvider]
     *
     * tick is called every tick
     *
     * start is called when the behavior starts, and stop vice versa
     *
     * canStillUse decides whether this behavior can run next tick if not defined it will always be true
     *
     * timedOut functions like canStillUse and takes priority over it, but only provides gameTime,
     * by default it stops the current behavior after its runtime completes
     *
     * extraStartConditions allows for extra logic on whether this behavior is valid/can run.
     * example
     * ```kotlin
     * val example = behavior {
     *     tick { level, owner, gameTime ->
     *        println(mem.get())
     *     }
     *     //...etc
     * }
     * ```
     */
    fun behavior(runtime: Int, builder: @BrainBuilderMarker BehaviorBuilder<T>.() -> Unit): BrainBehavior<T> {
        val obj = BehaviorBuilder<T>(refMap, runtime..runtime)
        builder(obj)
        val built = obj.build()
        behaviors.add(built)
        return built
    }

    /**
     * Defines a sensor.
     *
     * Sensor functions include: tick, require,
     * and any function defined in [BrainFunctionProvider]
     *
     * tick is called in random intervals between 1 and [scanTime][SensorBuilder.scanTime] ticks
     *
     * requirements defines what memories are loaded (if absent) when this sensor is activated
     * example
     * ```kotlin
     * val example = sensor {
     *     tick { level, owner, gameTime ->
     *        println(mem.get())
     *     }
     *     requirements {
     *         memoryName of MemoryStatus.VALUE_PRESENT
     *     }
     * }
     * ```
     */
    fun sensor(name: ResourceLocation, builder: @BrainBuilderMarker SensorBuilder<T>.() -> Unit) {
        val obj = SensorBuilder<T>(refMap)
        builder(obj)
        val sensor = obj.build()
        sensors.add(BrainRegistryHelper.registerSensor(name, sensor))
        sensorsToRegister.add(sensor)
    }

    fun sensor(sensor: SensorType<Sensor<T>>) = sensors.add(sensor)

    fun setDefaultActivity(activity: Activity) {
        defaultActivity = activity
    }

    /**
     * Defines a sensor.
     *
     * Sensor functions include: tick, require,
     * and any function defined in [BrainFunctionProvider].
     *
     * tick is called in random intervals between 1 and [scanTime][SensorBuilder.scanTime] ticks.
     *
     * Require defines what memories are loaded (if absent) when this sensor is activated.
     * ```kotlin
     * val example = sensor {
     *     tick { level, owner, gameTime ->
     *        println(mem.get())
     *     }
     *     requirements {
     *         memoryName of MemoryStatus.VALUE_PRESENT
     *     }
     * }
     * ```
     */
    fun sensor(location: ResourceLocation, sensor: Sensor<T>) {
        sensors.add(BrainRegistryHelper.registerSensor(location, sensor))
    }


    /**
     * example
     * ```kotlin
     * val example = activity {
     *     random {
     *         single(someBehavior)
     *         random {
     *            single(10..100) {
     *                //...do stuff
     *            }
     *            single(someOtherBehavior)
     *         }
     *     }
     *     requirements {
     *         memoryName of MemoryStatus.VALUE_PRESENT
     *     }
     * }
     * ```
     * @param location Name by which you can reference other activities with [ResourceLocation.path],
     * [doActivityIfValid][BrainFunctionProvider.doActivityIfValid], and [doFirstValidActivity][BrainFunctionProvider.doFirstValidActivity].
     * Self referencing with this can be done but not by reference name.
     *
     * If no valid activities are found [defaultActivity] will be used
     */
    fun activity(location: ResourceLocation, builder: @BrainBuilderMarker ActivityBuilder<T>.() -> Unit): Activity {
        val obj = ActivityBuilder<T>(refMap, location)
        builder(obj)
        val activity = obj.build()

        activities[location.path] = activity
        return activity.activity
    }

    /**
     * Defines a [line of sight][net.thebrokenscript.brokencore.api.brain.sensors.LineOfSightSensor] sensor.
     *
     * Called in random intervals between 1 and [scanTime] ticks
     */
    fun lineOfSight(
        location: ResourceLocation,
        scanTime: Int,
        bounds: AABB = AABB.of(BoundingBox.infinite()),
        predicate: (Entity) -> Boolean
    ) {
        sensor(location, LineOfSightSensor(scanTime, bounds, predicate))
    }

    private fun build() = BuiltBrain(
        sensors,
        activities,
        memories,
        defaultActivity
            ?: (if (!PlatformUtil.isDataGen()) null else throw RuntimeException("Default activity must be defined"))
    )

    companion object {

        operator fun <T : LivingEntity> invoke(init: @BrainBuilderMarker BrainBuilder<T>.() -> Unit): BuiltBrain<T> {
            val obj = BrainBuilder<T>(false)
            obj.init()
            val built = obj.build()
            built.register()
            obj.behaviors.forEach {
                if (it is BaseBehavior<*>) it.register()
            }
            obj.sensorsToRegister.forEach {
                if (it is BaseSensor<*>) it.register()
            }
            return built
        }
    }
}

@BrainBuilderMarker
class SensorBuilder<T : LivingEntity>(val refMap: HashMap<String, Activity>) {
    private var tickFunc: (BrainFunctionProvider.(level: ServerLevel, owner: T) -> Unit)? = null
    private var requireFunc: (() -> Set<MemoryModuleType<*>>)? = null
    private var scanTimeSet = false
    var scanTime: Int = 20
        set(v) {
            if (!scanTimeSet) {
                field = v
                scanTimeSet = true
            } else throw RuntimeException("scan time was already set")
        }

    /**
     * See [sensor][BrainBuilder.sensor].
     */
    fun tick(func: @BrainBuilderMarker BrainFunctionProvider.(level: ServerLevel, owner: T) -> Unit) {
        if (tickFunc == null) tickFunc = func
        else throw RuntimeException("tick already defined")
    }

    /**
     * See [sensor][BrainBuilder.sensor].
     */
    fun requirements(vararg params: MemoryModuleType<*>) {
        val params = params.toSet()
        if (requireFunc == null) requireFunc = { params }
        else throw RuntimeException("require already defined")
    }

    internal fun build(): Sensor<T> {
        if (tickFunc == null) throw NullPointerException("tick not defined")
        if (requireFunc == null) throw NullPointerException("require not defined")
        return BrainSensor(scanTime, tickFunc!!, requireFunc!!, refMap)
    }
}

class ActivityBuilder<T : LivingEntity>(
    private val refMap: Map<String, Activity>, private val name: ResourceLocation, private val fromType: Int = 0
) {
    private val map = mutableListOf<Pair<Int, BehaviorControl<T>>>()
    private var conditions = hashSetOf<MojPair<MemoryModuleType<*>, MemoryStatus>>()
    private var forgettable = setOf<MemoryModuleType<*>>()
    private var mapType = 0


    /**
     * Defines a behavior.
     */
    fun single(runtimeRange: IntRange, priority: Int = 0, builder: @BrainBuilderMarker BehaviorBuilder<T>.() -> Unit) {
        if (mapType != 0 && fromType != 1) throw RuntimeException("Behavior already defined")
        val obj = BehaviorBuilder<T>(refMap, runtimeRange)
        builder(obj)
        val built = obj.build()
        map.add(priority to built)
        mapType = 1
    }

    /**
     * Defines a behavior.
     */
    fun single(runtime: Int, priority: Int = 0, builder: @BrainBuilderMarker BehaviorBuilder<T>.() -> Unit) {
        single(runtime..runtime, priority, builder)
    }

    /**
     * Defines a behavior.
     */
    fun single(behavior: BehaviorControl<T>, priority: Int = 0) {
        if (mapType != 0 && fromType != 1) throw RuntimeException("Behavior already defined")
        map.add(priority to behavior)
        mapType = 1
    }
    /**
     * Use a [random][RandomStroll] behavior.
     */
    @Suppress("UNCHECKED_CAST")
    fun stroll(
        priority: Int,
        maxHorizontalDistance: Int,
        maxVerticalDistance: Int,
        speedMod: Float = 1.0f,
    ) {
        val ctrl = RandomStroll.stroll(speedMod, maxHorizontalDistance, maxVerticalDistance) as? BehaviorControl<T> ?:
            throw IllegalArgumentException("To use stroll an entity must be able to pathfind.")
        single(ctrl, priority)
    }
    /**
     * Picks a random behavior that is not running does not consider priority
     */
    fun random(priority: Int = 0, func: @BrainBuilderMarker ActivityBuilder<T>.() -> Unit) {
        if (mapType != 0 && fromType != 1) throw RuntimeException("Behavior already defined")
        val builder = ActivityBuilder<T>(refMap, name, 1)
        func.invoke(builder)
        val list = buildList {
            builder.map.forEach {
                add(MojPair(it.second, 0))
            }
        }
        map.add(priority to RunOne(list))
        mapType = 1
    }

    /**
     * Picks a random behavior that is not running does consider priority.
     */
    fun pick(priority: Int = 0, func: @BrainBuilderMarker ActivityBuilder<T>.() -> Unit) {
        if (mapType != 0 && fromType != 1) throw RuntimeException("Behavior already defined")
        val builder = ActivityBuilder<T>(refMap, name, 1)
        func.invoke(builder)
        val list = buildList {
            builder.map.forEach {
                add(MojPair(it.second, it.first))
            }
        }
        map.add(priority to RunOne(list))
        mapType = 1
    }

    /**
     * Runs the first valid activity in definition order sorted by priority.
     */
    fun first(priority: Int = 0, func: @BrainBuilderMarker ActivityBuilder<T>.() -> Unit) {
        if (mapType != 0 && fromType != 1) throw RuntimeException("Behavior already defined")
        val builder = ActivityBuilder<T>(refMap, name, 1)
        func.invoke(builder)
        val list = buildList {
            builder.map.forEach {
                add(MojPair(it.second, it.first))
            }
        }
        map.add(
            priority to GateBehavior(
                ImmutableMap.of(),
                ImmutableSet.of(),
                GateBehavior.OrderPolicy.ORDERED,
                GateBehavior.RunningPolicy.TRY_ALL,
                list.sortedBy { it.second })
        )
        mapType = 1
    }

    /**
     * Memories provided here must match the provided status to be able to start.
     */
    fun require(func: @BrainBuilderMarker ActivityConditionBuilder.() -> Unit) {
        mapType = 2
        func(ActivityConditionBuilder())
    }

    /**
     * Memories provided here will be forgotten after the activity stops.
     */
    fun forget(memories: Set<MemoryModuleType<*>>) {
        forgettable = memories
        mapType = 3
    }

    /**
     * Memories provided here will be forgotten after the activity stops.
     */
    fun forget(vararg memories: MemoryModuleType<*>) {
        forgettable = memories.toSet()
        mapType = 3
    }

    /**
     * Behaviors here will only ever run once.
     */
    fun once(runtime: IntRange, priority: Int = 0, behavior: @BrainBuilderMarker BehaviorBuilder<T>.() -> Unit) {
        if (mapType != 0 && fromType != 1) throw RuntimeException("Behavior already defined")
        val obj = BehaviorBuilder<T>(refMap, runtime)
        behavior(obj)
        map.add(priority to obj.build())
        mapType = 1
    }

    inner class OneShotBehavior<T : LivingEntity>(val behavior: BrainBehavior<T>) : OneShot<T>() {
        override fun trigger(
            level: ServerLevel, entity: T, gameTime: Long
        ): Boolean {
            behavior.startFunc?.invoke(BrainFunctionProvider(entity to refMap), level, entity, gameTime)
            return true
        }
    }

    internal fun build(): UnbuiltActivity<T> {
        val list = ImmutableList.builder<MojPair<Int, BehaviorControl<T>>>()
        if (mapType == 0) throw RuntimeException("Behaviors cannot be empty")
        if (mapType == 2 && conditions.isEmpty()) throw RuntimeException("No conditions defined for conditional")
        map.forEach {
            list.add(MojPair(it.first, it.second))
        }

        return UnbuiltActivity(
            BrainRegistryHelper.registerActivity(name),
            list.build(),
            if (mapType == 2) conditions.toSet() else null,
            forgettable
        )
    }

    inner class ActivityConditionBuilder {
        infix fun <T> MemoryModuleType<T>.of(status: MemoryStatus) {
            conditions.add(MojPair(this, status))
        }
    }
}
private typealias BehaviorList<T> = ImmutableList<MojPair<Int, BehaviorControl<T>>>
private typealias BehaviorCast = ImmutableList<MojPair<Int, BehaviorControl<LivingEntity>>>

class UnbuiltActivity<T : LivingEntity>(
    val activity: Activity,
    val behaviors: BehaviorList<T>,
    val conditions: Set<MojPair<MemoryModuleType<*>, MemoryStatus>>?,
    val forget: Set<MemoryModuleType<*>>
) {
    @Suppress("UNCHECKED_CAST")
    fun addTo(entity: T) {
        entity.brain.addActivityAndRemoveMemoriesWhenStopped(
            activity,
            // I love generic type jank
            behaviors as BehaviorCast, conditions ?: setOf(), forget
        )
    }

    @Suppress("UNCHECKED_CAST")
    fun addTo(brain: Brain<T>) {
        brain.addActivityAndRemoveMemoriesWhenStopped(
            activity,
            // I love generic type jank
            behaviors as BehaviorCast, conditions ?: setOf(), forget
        )
    }
}


class BehaviorBuilder<T : LivingEntity>(val refMap: Map<String, Activity>, private val runtimeRange: IntRange) {
    private var startFunc: (BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Unit)? = null
    private var tickFunc: (BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Unit)? = null
    private var stopFunc: (BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Unit)? = null
    private var canStillUseFunc: (BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Boolean)? =
        null
    private var extraStartConditions: (BrainFunctionProvider.(level: ServerLevel, owner: T) -> Boolean)? = null
    private var timedOutFunc: ((gameTime: Long) -> Boolean)? = null
    private var requiredMemories: Map<MemoryModuleType<*>, MemoryStatus>? = null

    /**
     * Entries here must match the [MemoryStatus] for this behavior to start.
     * You may define entries like so
     * ```kotlin
     * memory of MemoryStatus.(value)
     *```
     */
    fun require(builder: @BrainBuilderMarker MemoryRequireBuilder.() -> Unit) {
        if (requiredMemories != null) throw RuntimeException("require already defined")
        val builderObj = MemoryRequireBuilder()
        builder.invoke(builderObj)
        requiredMemories = builderObj.build()
    }

    /**
     * See [behavior][BrainBuilder.behavior].
     */
    fun stop(func: @BrainBuilderMarker BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Unit) {
        if (stopFunc == null) stopFunc = func
        else throw RuntimeException("stopFunc already defined")
    }

    /**
     * See [behavior][BrainBuilder.behavior].
     */
    fun tick(func: @BrainBuilderMarker BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Unit) {
        if (tickFunc == null) tickFunc = func
        else throw RuntimeException("tick already defined")
    }

    /**
     * See [behavior][BrainBuilder.behavior].
     */
    fun start(func: @BrainBuilderMarker BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Unit) {
        if (startFunc == null) startFunc = func
        else throw RuntimeException("startFunc already defined")
    }

    /**
     * See [behavior][BrainBuilder.behavior].
     */
    fun canStillUse(func: @BrainBuilderMarker BrainFunctionProvider.(level: ServerLevel, owner: T, gameTime: Long) -> Boolean) {
        if (canStillUseFunc == null) canStillUseFunc = func
        else throw RuntimeException("canStillUse already defined")
    }

    /**
     * See [behavior][BrainBuilder.behavior].
     */
    fun extraStartConditions(func: @BrainBuilderMarker BrainFunctionProvider.(level: ServerLevel, owner: T) -> Boolean) {
        if (extraStartConditions == null) extraStartConditions = func
        else throw RuntimeException("extraStartConditions already defined")
    }

    /**
     * See [behavior][BrainBuilder.behavior].
     */
    fun timedOut(func: (gameTime: @BrainBuilderMarker Long) -> Boolean) {
        if (timedOutFunc == null) timedOutFunc = func
        else throw RuntimeException("timedOut already defined")
    }

    internal fun build(): BrainBehavior<T> {
        return BrainBehavior(
            runtimeRange,
            requiredMemories,
            startFunc,
            tickFunc,
            stopFunc,
            canStillUseFunc,
            extraStartConditions,
            refMap,
            timedOutFunc
        )
    }
}

class MemoryRequireBuilder {
    private val memoryMap = mutableMapOf<MemoryModuleType<*>, MemoryStatus>()

    infix fun <T> MemoryModuleType<T>.of(status: MemoryStatus) {
        memoryMap[this] = status
    }

    internal fun build() = memoryMap.toMap()
}

class BrainFunctionProvider(private val pair: Pair<LivingEntity, Map<String, Activity>>) {

    fun <T> MemoryModuleType<T>.set(value: T) {
        pair.first.brain.setMemory(this, value)
    }

    fun <T> MemoryModuleType<T>.setTemporary(value: T & Any, lifetime: Long) {
        pair.first.brain.setMemoryWithExpiry(this, value, lifetime)
    }

    fun doFirstValidActivity(vararg activities: Activity) {
        pair.first.brain.setActiveActivityToFirstValid(activities.toList())
    }

    fun doFirstValidActivity(activities: List<Activity>) {
        pair.first.brain.setActiveActivityToFirstValid(activities)
    }

    fun doActivityIfValid(activity: Activity) {
        pair.first.brain.setActiveActivityIfPossible(activity)
    }

    fun doFirstValidActivity(vararg refNames: String) {
        pair.first.brain.setActiveActivityToFirstValid(
            buildList {
                for (it in refNames) {
                    val v = pair.second[it] ?: continue
                    add(v)
                }
            })
    }

    @JvmName("doFirstValidActivityString")
    fun doFirstValidActivity(refNameStrings: List<String>) {
        pair.first.brain.setActiveActivityToFirstValid(
            buildList {
                for (it in refNameStrings) {
                    val v = pair.second[it] ?: continue
                    add(v)
                }
            })
    }

    fun doActivityIfValid(refName: String) {
        val v = pair.second[refName] ?: return
        pair.first.brain.setActiveActivityIfPossible(v)
    }

    fun <T> MemoryModuleType<T>.get(): T? {
        return pair.first.brain.getMemory(this).orElse(null)
    }

    fun MemoryModuleType<Boolean>.get() = pair.first.brain.getMemory(this).orElse(null) ?: false

    fun MemoryModuleType<Int>.get() = pair.first.brain.getMemory(this).orElse(null) ?: 0
    fun MemoryModuleType<Int>.inc(by: Int = 1) = set(get() + by)
    fun MemoryModuleType<Int>.dec(by: Int = 1) = set(get() - by)
    fun MemoryModuleType<Long>.get() = pair.first.brain.getMemory(this).orElse(null) ?: 0
    fun MemoryModuleType<Long>.inc(by: Long = 1) = set(get() + by)
    fun MemoryModuleType<Long>.dec(by: Long = 1) = set(get() - by)
}

fun <T> MemoryModuleType<T>.set(entity: LivingEntity, value: T) = entity.brain.setMemory(this, value)
fun <T> MemoryModuleType<T>.get(entity: LivingEntity): T? = entity.brain.getMemory(this).orElse(null)

@JvmName("incInt")
fun MemoryModuleType<Int>.inc(entity: LivingEntity, by: Int = 1) = set(entity, get(entity) + by)

@JvmName("decInt")
fun MemoryModuleType<Int>.dec(entity: LivingEntity, by: Int = 1) = set(entity, get(entity) - by)

@JvmName("incLong")
fun MemoryModuleType<Long>.inc(entity: LivingEntity, by: Long = 1) = set(entity, get(entity) + by)

@JvmName("decLong")
fun MemoryModuleType<Long>.dec(entity: LivingEntity, by: Long = 1) = set(entity, get(entity) - by)

@JvmName("getBool")
fun MemoryModuleType<Boolean>.get(entity: LivingEntity) = entity.brain.getMemory(this).orElse(null) ?: false

@JvmName("getInt")
fun MemoryModuleType<Int>.get(entity: LivingEntity) = entity.brain.getMemory(this).orElse(null) ?: 0

@JvmName("getLong")
fun MemoryModuleType<Long>.get(entity: LivingEntity) = entity.brain.getMemory(this).orElse(null) ?: 0L

@JvmName("getFloat")
fun MemoryModuleType<Float>.get(entity: LivingEntity) = entity.brain.getMemory(this).orElse(null) ?: 0f

@JvmName("getDouble")
fun MemoryModuleType<Double>.get(entity: LivingEntity) = entity.brain.getMemory(this).orElse(null) ?: 0.0

// context parameter variants

@JvmName("cx\$set")
context(entity: E)
fun <E : LivingEntity, T> MemoryModuleType<T>.set(value: T) = entity.brain.setMemory(this, value)

@JvmName("cx\$get")
context(entity: E)
fun <E : LivingEntity, T> MemoryModuleType<T>.get(): T? = entity.brain.getMemory(this).orElse(null)

@JvmName("cx\$incInt")
context(entity: E)
fun <E : LivingEntity> MemoryModuleType<Int>.inc(by: Int = 1) = set(entity, get(entity) + by)

@JvmName("cx\$decInt")
context(entity: E)
fun <E : LivingEntity> MemoryModuleType<Int>.dec(by: Int = 1) = set(entity, get(entity) - by)

@JvmName("cx\$incLong")
context(entity: E)
fun <E : LivingEntity> MemoryModuleType<Long>.inc(by: Long = 1) = set(entity, get(entity) + by)

@JvmName("cx\$decLong")
context(entity: E)
fun <E : LivingEntity> MemoryModuleType<Long>.dec(by: Long = 1) = set(entity, get(entity) - by)

@JvmName("cx\$getBool")
context(entity: E)
fun <E : LivingEntity> MemoryModuleType<Boolean>.get() = entity.brain.getMemory(this).orElse(null) ?: false

@JvmName("cx\$getInt")
context(entity: E)
fun <E : LivingEntity> MemoryModuleType<Int>.get() = entity.brain.getMemory(this).orElse(null) ?: 0

@JvmName("cx\$getLong")
context(entity: E)
fun <E : LivingEntity> MemoryModuleType<Long>.get() = entity.brain.getMemory(this).orElse(null) ?: 0L

@JvmName("cx\$getFloat")
context(entity: E)
fun <E : LivingEntity> MemoryModuleType<Float>.get() = entity.brain.getMemory(this).orElse(null) ?: 0f

@JvmName("cx\$getDouble")
context(entity: E)
fun <E : LivingEntity> MemoryModuleType<Double>.get() = entity.brain.getMemory(this).orElse(null) ?: 0.0
