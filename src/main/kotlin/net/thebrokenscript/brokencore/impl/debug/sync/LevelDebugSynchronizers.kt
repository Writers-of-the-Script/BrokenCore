package net.thebrokenscript.brokencore.impl.debug.sync

import net.minecraft.core.BlockPos
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ai.village.poi.PoiRecord
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.chunk.LevelChunk
import net.thebrokenscript.brokencore.api.dsl.sendPacket
import net.thebrokenscript.brokencore.impl.debug.DebugRegistries
import net.thebrokenscript.brokencore.impl.debug.info.DebugBlockValue
import net.thebrokenscript.brokencore.impl.debug.info.DebugEntityValue
import net.thebrokenscript.brokencore.impl.debug.packets.DebugPackets
import net.thebrokenscript.brokencore.impl.debug.subscribers.ServerDebugSubscribers
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription
import net.thebrokenscript.brokencore.impl.debug.sync.TrackingDebugSynchronizer.*
import net.thebrokenscript.brokencore.impl.debug.util.*
import net.thebrokenscript.brokencore.impl.debug.util.DebugValueSource.Registration
import net.thebrokenscript.brokencore.impl.debug.util.DebugValueSource.ValueGetter


class LevelDebugSynchronizers(private val level: ServerLevel) {
    private val allSynchronizers = mutableListOf<TrackingDebugSynchronizer<*>>()
    private val sourceSynchronizers = mutableMapOf<DebugSubscription<*>, SourceSynchronizer<*>>()
    private val poiSynchronizer = PoiSynchronizer()
    private val villageSectionSynchronizer = VillageSectionSynchronizer()
    private var sleeping = true
    private var enabledSubscriptions = setOf<DebugSubscription<*>>()

    init {
        for (subscription in DebugRegistries.DEBUG_SUBSCRIPTION) {
            if (subscription.valueStreamCodec != null) {
                sourceSynchronizers[subscription] = SourceSynchronizer(subscription)
            }
        }

        allSynchronizers.addAll(sourceSynchronizers.values)
        allSynchronizers.add(poiSynchronizer)
        allSynchronizers.add(villageSectionSynchronizer)
    }

    fun tick(serverSubscribers: ServerDebugSubscribers) {
        enabledSubscriptions = serverSubscribers.enabledSubscriptions()

        val shouldSleep = enabledSubscriptions.isEmpty()

        if (sleeping != shouldSleep) {
            sleeping = shouldSleep

            if (shouldSleep) {
                for (synchronizer in allSynchronizers) {
                    synchronizer.clear()
                }
            } else {
                wakeUp()
            }
        }

        if (!sleeping) {
            for (synchronizer in allSynchronizers) {
                synchronizer.tick(level)
            }
        }
    }

    private fun wakeUp() {
        val chunkMap = level.chunkSource.chunkMap

        chunkMap.forEachReadyToSendChunk(::registerChunk)

        for (entity in level.allEntities) {
            if (chunkMap.isTrackedByAnyPlayer(entity)) {
                registerEntity(entity)
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> getSourceSynchronizer(subscription: DebugSubscription<T>): SourceSynchronizer<T> {
        return sourceSynchronizers[subscription] as SourceSynchronizer<T>
    }

    fun registerChunk(chunk: LevelChunk) {
        if (!sleeping) {
            chunk.registerDebugValues(level, object : Registration {
                override fun <T> register(subscription: DebugSubscription<T>, getter: ValueGetter<T>) {
                    getSourceSynchronizer(subscription).registerChunk(chunk.pos, getter)
                }
            })

            chunk.getBlockEntities().values.forEach(::registerBlockEntity)
        }
    }

    fun dropChunk(chunkPos: ChunkPos) {
        if (!sleeping) {
            for (synchronizer in sourceSynchronizers.values) {
                synchronizer.dropChunk(chunkPos)
            }
        }
    }

    fun registerBlockEntity(blockEntity: BlockEntity) {
        if (!sleeping) {
            if (blockEntity is DebugValueSource) blockEntity.`bc$registerDebugValues`(level, object : Registration {
                override fun <T> register(subscription: DebugSubscription<T>, getter: ValueGetter<T>) {
                    getSourceSynchronizer(subscription).registerBlockEntity(blockEntity.blockPos, getter)
                }
            })
        }
    }

    fun dropBlockEntity(blockPos: BlockPos) {
        if (!sleeping) {
            for (synchronizer in sourceSynchronizers.values) {
                synchronizer.dropBlockEntity(level, blockPos)
            }
        }
    }

    fun registerEntity(entity: Entity) {
        if (!sleeping) {
            if (entity is DebugValueSource) entity.`bc$registerDebugValues`(level, object : Registration {
                override fun <T> register(subscription: DebugSubscription<T>, getter: ValueGetter<T>) {
                    getSourceSynchronizer(subscription).registerEntity(entity.getUUID(), getter)
                }
            })
        }
    }

    fun dropEntity(entity: Entity) {
        if (!sleeping) {
            for (synchronizer in sourceSynchronizers.values) {
                synchronizer.dropEntity(entity)
            }
        }
    }

    fun startTrackingChunk(player: ServerPlayer, chunkPos: ChunkPos) {
        if (!sleeping) {
            for (synchronizer in allSynchronizers) {
                synchronizer.startTrackingChunk(player, chunkPos)
            }
        }
    }

    fun startTrackingEntity(player: ServerPlayer, entity: Entity) {
        if (!sleeping) {
            for (synchronizer in allSynchronizers) {
                synchronizer.startTrackingEntity(player, entity)
            }
        }
    }

    fun registerPoi(poi: PoiRecord) {
        if (!sleeping) {
            poiSynchronizer.onPoiAdded(level, poi)
            villageSectionSynchronizer.onPoiAdded(level, poi)
        }
    }

    fun updatePoi(pos: BlockPos) {
        if (!sleeping) {
            poiSynchronizer.onPoiTicketCountChanged(level, pos)
        }
    }

    fun dropPoi(pos: BlockPos) {
        if (!sleeping) {
            poiSynchronizer.onPoiRemoved(level, pos)
            villageSectionSynchronizer.onPoiRemoved(level, pos)
        }
    }

    fun hasAnySubscriberFor(subscription: DebugSubscription<*>?) = enabledSubscriptions.contains(subscription)

    fun <T> sendBlockValue(blockPos: BlockPos, subscription: DebugSubscription<T>, value: T) {
        if (hasAnySubscriberFor(subscription)) {
            broadcastToTracking(
                ChunkPos(blockPos),
                subscription,
                DebugPackets.S2C_BLOCK_VALUE.of(DebugBlockValue(blockPos, subscription.packUpdate(value)))
            )
        }
    }

    fun <T> clearBlockValue(blockPos: BlockPos, subscription: DebugSubscription<T>) {
        if (hasAnySubscriberFor(subscription)) {
            broadcastToTracking(
                ChunkPos(blockPos),
                subscription,
                DebugPackets.S2C_BLOCK_VALUE.of(DebugBlockValue(blockPos, subscription.emptyUpdate()))
            )
        }
    }

    fun <T> sendEntityValue(entity: Entity, subscription: DebugSubscription<T>, value: T) {
        if (hasAnySubscriberFor(subscription)) {
            broadcastToTracking(
                entity,
                subscription,
                DebugPackets.S2C_ENTITY_VALUE.of(DebugEntityValue(entity.id, subscription.packUpdate(value)))
            )
        }
    }

    fun <T> clearEntityValue(entity: Entity, subscription: DebugSubscription<T>) {
        if (hasAnySubscriberFor(subscription)) {
            broadcastToTracking(
                entity,
                subscription,
                DebugPackets.S2C_ENTITY_VALUE.of(DebugEntityValue(entity.id, subscription.emptyUpdate()))
            )
        }
    }

    fun <T> broadcastEventToTracking(blockPos: BlockPos, subscription: DebugSubscription<T>, value: T) {
        if (hasAnySubscriberFor(subscription)) {
            broadcastToTracking(
                ChunkPos(blockPos), subscription, DebugPackets.S2C_EVENT.of(subscription.packEvent(value))
            )
        }
    }

    private fun <T : CustomPacketPayload> broadcastToTracking(
        trackedChunk: ChunkPos, subscription: DebugSubscription<*>, packet: T
    ) {
        for (player in level.chunkSource.chunkMap.getPlayers(trackedChunk, false)) {
            if (player.debugSubscriptions.contains(subscription)) {
                player.sendPacket(packet)
            }
        }
    }

    private fun <T : CustomPacketPayload> broadcastToTracking(
        trackedEntity: Entity, subscription: DebugSubscription<*>, packet: T
    ) {
        level.chunkSource.chunkMap.sendToTrackingPlayersFiltered(trackedEntity, packet) {
            it.debugSubscriptions.contains(subscription)
        }
    }
}