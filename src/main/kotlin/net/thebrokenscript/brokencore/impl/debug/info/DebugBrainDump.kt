package net.thebrokenscript.brokencore.impl.debug.info

import io.netty.buffer.ByteBuf
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.game.DebugEntityNameGenerator
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.StringUtil
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.BlockPosTracker
import net.minecraft.world.entity.ai.behavior.EntityTracker
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.monster.warden.Warden
import net.minecraft.world.entity.npc.InventoryCarrier
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.schedule.Activity
import net.thebrokenscript.brokencore.impl.debug.util.BigStreamCodec
import net.thebrokenscript.brokencore.impl.debug.util.brain.BrainVisitor
import net.thebrokenscript.brokencore.impl.debug.util.brain.forEach
import net.thebrokenscript.brokencore.impl.mixin.devtool.NearestVisibleLivingEntitiesAccessor
import java.util.*
import kotlin.jvm.optionals.toList

@JvmRecord
data class DebugBrainDump(
    val name: String,
    val profession: String,
    val xp: Int,
    val health: Float,
    val maxHealth: Float,
    val inventory: String,
    val wantsGolem: Boolean,
    val angerLevel: Int,
    val activities: List<String>,
    val behaviors: List<String>,
    val memories: List<String>,
    val gossips: List<String>,
    val pois: Set<BlockPos>,
    val potentialPois: Set<BlockPos>,
) {
    fun hasPoi(poiPos: BlockPos) = pois.contains(poiPos)
    fun hasPotentialPoi(poiPos: BlockPos) = potentialPois.contains(poiPos)

    companion object {
        val STREAM_CODEC: StreamCodec<ByteBuf, DebugBrainDump> = BigStreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            DebugBrainDump::name,
            ByteBufCodecs.STRING_UTF8,
            DebugBrainDump::profession,
            ByteBufCodecs.INT,
            DebugBrainDump::xp,
            ByteBufCodecs.FLOAT,
            DebugBrainDump::health,
            ByteBufCodecs.FLOAT,
            DebugBrainDump::maxHealth,
            ByteBufCodecs.STRING_UTF8,
            DebugBrainDump::inventory,
            ByteBufCodecs.BOOL,
            DebugBrainDump::wantsGolem,
            ByteBufCodecs.INT,
            DebugBrainDump::angerLevel,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
            DebugBrainDump::activities,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
            DebugBrainDump::behaviors,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
            DebugBrainDump::memories,
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
            DebugBrainDump::gossips,
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.collection(::HashSet)),
            DebugBrainDump::pois,
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.collection(::HashSet)),
            DebugBrainDump::potentialPois,
            ::DebugBrainDump
        )

        @Suppress("DEPRECATION")
        @JvmStatic
        fun takeBrainDump(serverLevel: ServerLevel, entity: LivingEntity): DebugBrainDump {
            val name = DebugEntityNameGenerator.getEntityName(entity)
            val profession = if (entity is Villager) entity.villagerData.profession.name else ""
            val xp = if (entity is Villager) entity.villagerXp else 0

            val health = entity.health
            val maxHealth = entity.maxHealth
            val brain = entity.getBrain()
            val gameTime = entity.level().gameTime

            val inventoryStr = when (entity) {
                is InventoryCarrier -> if (entity.inventory.isEmpty) "" else entity.inventory.toString()
                else -> ""
            }

            val wantsGolem = entity is Villager && entity.wantsToSpawnGolem(gameTime)
            val angerLevel = if (entity is Warden) entity.clientAngerLevel else -1
            val activities = brain.activeActivities.map(Activity::getName).toList()

            val behaviors = brain.getRunningBehaviors().map { it.debugString() }.toList()
            val memories = getMemoryDescriptions(serverLevel, entity, gameTime)

            val pois = getKnownBlockPositions(
                brain, MemoryModuleType.JOB_SITE, MemoryModuleType.HOME, MemoryModuleType.MEETING_POINT
            )

            val potentialPois = getKnownBlockPositions(brain, MemoryModuleType.POTENTIAL_JOB_SITE)
            val gossips = if (entity is Villager) getVillagerGossips(entity) else mutableListOf()

            return DebugBrainDump(
                name,
                profession!!,
                xp,
                health,
                maxHealth,
                inventoryStr,
                wantsGolem,
                angerLevel,
                activities,
                behaviors,
                memories,
                gossips,
                pois,
                potentialPois
            )
        }

        @SafeVarargs
        private fun getKnownBlockPositions(brain: Brain<*>, vararg memories: MemoryModuleType<GlobalPos>) = memories
            .asSequence()
            .filter(brain::hasMemoryValue)
            .map(brain::getMemory)
            .flatMap(Optional<GlobalPos>::toList)
            .map(GlobalPos::pos)
            .toSet()

        private fun getVillagerGossips(villager: Villager) = villager.gossips.gossipEntries.flatMap { (uuid, entries) ->
            val name = DebugEntityNameGenerator.getEntityName(uuid)

            entries.map { (ty, value) -> "$name: $ty: $value" }
        }.toList()

        private fun getMemoryDescriptions(level: ServerLevel, body: LivingEntity, timestamp: Long): List<String> {
            val result = mutableListOf<String>()

            body.brain.forEach(object : BrainVisitor {
                override fun <U> acceptEmpty(type: MemoryModuleType<U>) =
                    collectResult(type, null, OptionalLong.empty())

                override fun <U> accept(type: MemoryModuleType<U>, value: U) =
                    collectResult(type, value, OptionalLong.empty())

                // NOTE: Should timestamp here actually be timeToLive? This is what exists in 26.3, so I'm using that...
                override fun <U> accept(type: MemoryModuleType<U>, value: U, timeToLive: Long) =
                    collectResult(type, value, OptionalLong.of(timestamp))

                private fun <U> collectResult(memoryType: MemoryModuleType<U>, value: U?, ttl: OptionalLong) {
                    val desc = getMemoryDescription(level, timestamp, memoryType, value, ttl)

                    result.add(StringUtil.truncateStringIfNecessary(desc, 255, true))
                }
            })

            return result
        }

        private fun <U> getMemoryDescription(
            level: ServerLevel, timestamp: Long, memoryType: MemoryModuleType<U>, maybeValue: U?, ttl: OptionalLong
        ): String {
            val desc = if (maybeValue != null) {
                if (memoryType == MemoryModuleType.HEARD_BELL_TIME) {
                    "${timestamp - (maybeValue as Long)} ticks ago"
                } else if (ttl.isPresent) {
                    "${getShortDescription(level, maybeValue)} (ttl: ${ttl.asLong})"
                } else {
                    getShortDescription(level, maybeValue)
                }
            } else {
                "-"
            }

            return "${BuiltInRegistries.MEMORY_MODULE_TYPE.getKey(memoryType).path}: $desc"
        }

        private fun getShortDescription(level: ServerLevel, obj: Any?): String = when (obj) {
            null -> "-"

            is UUID -> getShortDescription(level, level.getEntity(obj))
            is Entity -> DebugEntityNameGenerator.getEntityName(obj)
            is WalkTarget -> getShortDescription(level, obj.target)
            is EntityTracker -> getShortDescription(level, obj.entity)
            is GlobalPos -> getShortDescription(level, obj.pos)
            is BlockPosTracker -> getShortDescription(level, obj.currentBlockPosition())
            is DamageSource -> obj.entity?.let { getShortDescription(level, it) } ?: obj.toString()
            is Collection<*> -> "[" + obj.joinToString(", ") { getShortDescription(level, it) } + "]"

            is NearestVisibleLivingEntities -> getShortDescription(
                level, (obj as NearestVisibleLivingEntitiesAccessor).`bc$nearbyEntities`()
            )

            else -> obj.toString()
        }
    }
}