package net.thebrokenscript.brokencore.impl.debug.sync

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy
import net.minecraft.world.entity.ai.village.poi.PoiRecord
import net.minecraft.world.level.ChunkPos
import net.thebrokenscript.brokencore.api.dsl.sendPacket
import net.thebrokenscript.brokencore.impl.debug.info.DebugBlockValue
import net.thebrokenscript.brokencore.impl.debug.info.DebugChunkValue
import net.thebrokenscript.brokencore.impl.debug.info.DebugEntityValue
import net.thebrokenscript.brokencore.impl.debug.info.DebugPoiInfo
import net.thebrokenscript.brokencore.impl.debug.packets.DebugPackets
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubUpdate
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.util.*
import net.thebrokenscript.brokencore.impl.debug.util.DebugValueSource.ValueGetter
import net.thebrokenscript.brokencore.impl.mixin.devtool.ChunkMapAccessor
import java.util.*
import java.util.function.BiConsumer
import net.minecraft.util.Unit as MojUnit


abstract class TrackingDebugSynchronizer<T>(protected val subscription: DebugSubscription<T>) {
    private val subscribedPlayers = ObjectOpenHashSet<UUID>()

    fun tick(level: ServerLevel) {
        for (player in level.players()) {
            val wasSubscribed = subscribedPlayers.contains(player.getUUID())
            val isSubscribed = player.debugSubscriptions.contains(subscription)

            if (isSubscribed != wasSubscribed) {
                if (isSubscribed) {
                    addSubscriber(player)
                } else {
                    subscribedPlayers.remove(player.getUUID())
                }
            }
        }

        subscribedPlayers.removeIf { level.getPlayerByUUID(it) == null }

        if (!subscribedPlayers.isEmpty()) {
            pollAndSendUpdates(level)
        }
    }

    private fun addSubscriber(player: ServerPlayer) {
        subscribedPlayers.add(player.getUUID())

        player.chunkTrackingView.forEach {
            if (!player.connection.chunkSender.isPending(it.toLong())) {
                startTrackingChunk(player, it)
            }
        }

        player.serverLevel().chunkSource.chunkMap.forEachEntityTrackedBy(player) { startTrackingEntity(player, it) }
    }

    protected fun <T : CustomPacketPayload> sendToPlayersTrackingChunk(
        level: ServerLevel, trackedChunk: ChunkPos, packet: T
    ) {
        val chunkMap = level.chunkSource.chunkMap

        for (playerId in subscribedPlayers) {
            val player = level.getPlayerByUUID(playerId)

            if (player is ServerPlayer && (chunkMap as ChunkMapAccessor).`bc$isChunkTracked`(
                    player, trackedChunk.x, trackedChunk.z
                )
            ) {
                player.sendPacket(packet)
            }
        }
    }

    protected fun <T : CustomPacketPayload> sendToPlayersTrackingEntity(
        level: ServerLevel, trackedEntity: Entity, packet: T
    ) {
        level.chunkSource.chunkMap.sendToTrackingPlayersFiltered(
            trackedEntity, packet
        ) { subscribedPlayers.contains(it.getUUID()) }
    }

    fun startTrackingChunk(player: ServerPlayer, chunkPos: ChunkPos) {
        if (subscribedPlayers.contains(player.getUUID())) {
            sendInitialChunk(player, chunkPos)
        }
    }

    fun startTrackingEntity(player: ServerPlayer, entity: Entity) {
        if (subscribedPlayers.contains(player.getUUID())) {
            sendInitialEntity(player, entity)
        }
    }

    open fun clear() {
    }

    open fun pollAndSendUpdates(level: ServerLevel) {
    }

    open fun sendInitialChunk(player: ServerPlayer, chunkPos: ChunkPos) {
    }

    open fun sendInitialEntity(player: ServerPlayer, entity: Entity) {
    }

    class PoiSynchronizer : TrackingDebugSynchronizer<DebugPoiInfo>(DebugSubscriptions.POIS) {
        override fun sendInitialChunk(player: ServerPlayer, chunkPos: ChunkPos) {
            val level = player.level() as? ServerLevel ?: return
            val poiManager = level.poiManager

            poiManager.getInChunk({ true }, chunkPos, Occupancy.ANY).forEach {
                player.sendPacket(
                    DebugPackets.S2C_BLOCK_VALUE.of(
                        DebugBlockValue(it.pos, subscription.packUpdate(DebugPoiInfo(it)))
                    )
                )
            }
        }

        fun onPoiAdded(level: ServerLevel, record: PoiRecord) {
            sendToPlayersTrackingChunk(
                level, ChunkPos(record.pos), DebugPackets.S2C_BLOCK_VALUE.of(
                    DebugBlockValue(
                        record.pos, subscription.packUpdate(DebugPoiInfo(record))
                    )
                )
            )
        }

        fun onPoiRemoved(level: ServerLevel, poiPos: BlockPos) {
            sendToPlayersTrackingChunk(
                level,
                ChunkPos(poiPos),
                DebugPackets.S2C_BLOCK_VALUE.of(DebugBlockValue(poiPos, subscription.emptyUpdate()))
            )
        }

        fun onPoiTicketCountChanged(level: ServerLevel, poiPos: BlockPos) {
            val update = subscription.packUpdate(level.poiManager.getDebugPoiInfo(poiPos))

            sendToPlayersTrackingChunk(
                level, ChunkPos(poiPos), DebugPackets.S2C_BLOCK_VALUE.of(DebugBlockValue(poiPos, update))
            )
        }
    }

    class SourceSynchronizer<T>(subscription: DebugSubscription<T>) : TrackingDebugSynchronizer<T>(subscription) {
        private val chunkSources = mutableMapOf<ChunkPos, ValueSource<T>>()
        private val blockEntitySources = mutableMapOf<BlockPos, ValueSource<T>>()
        private val entitySources = mutableMapOf<UUID, ValueSource<T>>()

        override fun clear() {
            chunkSources.clear()
            blockEntitySources.clear()
            entitySources.clear()
        }

        override fun pollAndSendUpdates(level: ServerLevel) {
            for ((chunkPos, value) in chunkSources) {
                val update = value.pollUpdate(subscription)

                if (update != null) {
                    sendToPlayersTrackingChunk(
                        level, chunkPos, DebugPackets.S2C_CHUNK_VALUE.of(DebugChunkValue(chunkPos, update))
                    )
                }
            }

            for ((blockPos, value) in blockEntitySources) {
                val update = value.pollUpdate(subscription)

                if (update != null) {
                    val chunkPos = ChunkPos(blockPos)

                    sendToPlayersTrackingChunk(
                        level, chunkPos, DebugPackets.S2C_BLOCK_VALUE.of(DebugBlockValue(blockPos, update))
                    )
                }
            }

            for ((key, value) in entitySources) {
                val update = value.pollUpdate(subscription)

                if (update != null) {
                    val entity = Objects.requireNonNull(level.getEntity(key)) as Entity

                    sendToPlayersTrackingEntity(
                        level, entity, DebugPackets.S2C_ENTITY_VALUE.of(DebugEntityValue(entity.id, update))
                    )
                }
            }
        }

        fun registerChunk(chunkPos: ChunkPos, getter: ValueGetter<T>) {
            chunkSources[chunkPos] = ValueSource(getter)
        }

        fun registerBlockEntity(blockPos: BlockPos, getter: ValueGetter<T>) {
            blockEntitySources[blockPos] = ValueSource(getter)
        }

        fun registerEntity(entityId: UUID, getter: ValueGetter<T>) {
            entitySources[entityId] = ValueSource(getter)
        }

        fun dropChunk(chunkPos: ChunkPos) {
            chunkSources.remove(chunkPos)
            blockEntitySources.keys.removeIf(chunkPos::containsPos)
        }

        fun dropBlockEntity(level: ServerLevel, blockPos: BlockPos) {
            val source = blockEntitySources.remove(blockPos)

            if (source != null) {
                val chunkPos = ChunkPos(blockPos)

                sendToPlayersTrackingChunk(
                    level,
                    chunkPos,
                    DebugPackets.S2C_BLOCK_VALUE.of(DebugBlockValue(blockPos, subscription.emptyUpdate()))
                )
            }
        }

        fun dropEntity(entity: Entity) {
            entitySources.remove(entity.getUUID())
        }

        override fun sendInitialChunk(player: ServerPlayer, chunkPos: ChunkPos) {
            val chunkSource = chunkSources[chunkPos]

            if (chunkSource?.lastSyncedValue != null) {
                player.sendPacket(
                    DebugPackets.S2C_CHUNK_VALUE.of(
                        DebugChunkValue(
                            chunkPos, subscription.packUpdate(chunkSource.lastSyncedValue)
                        )
                    )
                )
            }

            for ((blockPos, value) in blockEntitySources) {
                val lastValue = value.lastSyncedValue

                if (lastValue != null) {
                    if (chunkPos.containsPos(blockPos)) {
                        player.sendPacket(
                            DebugPackets.S2C_BLOCK_VALUE.of(
                                DebugBlockValue(
                                    blockPos, subscription.packUpdate(lastValue)
                                )
                            )
                        )
                    }
                }
            }
        }

        override fun sendInitialEntity(player: ServerPlayer, entity: Entity) {
            val source = entitySources[entity.getUUID()]

            if (source?.lastSyncedValue != null) {
                player.sendPacket(
                    DebugPackets.S2C_ENTITY_VALUE.of(
                        DebugEntityValue(
                            entity.id, subscription.packUpdate(source.lastSyncedValue)
                        )
                    )
                )
            }
        }
    }

    private class ValueSource<T>(private val getter: ValueGetter<T>) {
        var lastSyncedValue: T? = null
            private set

        fun pollUpdate(subscription: DebugSubscription<T>): DebugSubUpdate<T>? {
            val newValue = getter.get()

            if (!Objects.equals(newValue, lastSyncedValue)) {
                lastSyncedValue = newValue

                return subscription.packUpdate(newValue)
            } else {
                return null
            }
        }
    }

    class VillageSectionSynchronizer : TrackingDebugSynchronizer<MojUnit>(DebugSubscriptions.VILLAGE_SECTIONS) {
        override fun sendInitialChunk(player: ServerPlayer, chunkPos: ChunkPos) {
            val level = player.level() as? ServerLevel ?: return
            val poiManager = level.poiManager

            poiManager.getInChunk({ true }, chunkPos, Occupancy.ANY).forEach { record ->
                val centerSection = SectionPos.of(record.pos)

                forEachVillageSectionUpdate(level, centerSection) { sectionPos, isVillage ->
                    val sectionBlockPos = sectionPos.center()

                    player.sendPacket(
                        DebugPackets.S2C_BLOCK_VALUE.of(
                            DebugBlockValue(
                                sectionBlockPos, subscription.packUpdate(if (isVillage) MojUnit.INSTANCE else null)
                            )
                        )
                    )
                }
            }
        }

        fun onPoiAdded(level: ServerLevel, record: PoiRecord) = sendVillageSectionsPacket(level, record.pos)
        fun onPoiRemoved(level: ServerLevel, poiPos: BlockPos) = sendVillageSectionsPacket(level, poiPos)

        private fun sendVillageSectionsPacket(level: ServerLevel, poiPos: BlockPos) {
            forEachVillageSectionUpdate(level, SectionPos.of(poiPos)) { sectionPos, isVillage ->
                val sectionBlockPos = sectionPos.center()

                if (isVillage) {
                    sendToPlayersTrackingChunk(
                        level, ChunkPos(sectionBlockPos), DebugPackets.S2C_BLOCK_VALUE.of(
                            DebugBlockValue(
                                sectionBlockPos, subscription.packUpdate(MojUnit.INSTANCE)
                            )
                        )
                    )
                } else {
                    sendToPlayersTrackingChunk(
                        level,
                        ChunkPos(sectionBlockPos),
                        DebugPackets.S2C_BLOCK_VALUE.of(DebugBlockValue(sectionBlockPos, subscription.emptyUpdate()))
                    )
                }
            }
        }

        companion object {
            private fun forEachVillageSectionUpdate(
                level: ServerLevel, centerSection: SectionPos, consumer: BiConsumer<SectionPos, Boolean>
            ) {
                for (offsetZ in -1..1) {
                    for (offsetX in -1..1) {
                        for (offsetY in -1..1) {
                            val sectionPos = centerSection.offset(offsetX, offsetY, offsetZ)

                            if (level.isVillage(sectionPos.center())) {
                                consumer.accept(sectionPos, true)
                            } else {
                                consumer.accept(sectionPos, false)
                            }
                        }
                    }
                }
            }
        }
    }
}