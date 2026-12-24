package net.thebrokenscript.brokencore.impl.debug.subscribers

import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.core.BlockPos
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.Level
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess.EventVisitor
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.packets.DebugPackets
import net.thebrokenscript.brokencore.impl.debug.renderer.*
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubEvent
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubUpdate
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.util.containsPos
import net.thebrokenscript.brokencore.impl.mixin.devtool.LevelAccessor
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import java.util.function.BiConsumer
import java.util.function.Predicate

class ClientDebugSubscriber(private val connection: ClientPacketListener) {
    private var remoteSubscriptions = mutableSetOf<DebugSubscription<*>>()
    private val valuesBySubscription = mutableMapOf<DebugSubscription<*>, ValueMaps<*>>()

    private fun requestedSubscriptions(): MutableSet<DebugSubscription<*>> {
        val subscriptions = ReferenceOpenHashSet<DebugSubscription<*>>()

        if (DebugOptions.DEBUG_ENABLED.enabled) {
            addFlag(subscriptions, DebugSubscriptions.BEES, BeeDebugRenderer.enabled)
            addFlag(subscriptions, DebugSubscriptions.BEE_HIVES, BeeHiveDebugRenderer.enabled)
            addFlag(subscriptions, DebugSubscriptions.BRAINS, BrainDebugRenderer.enabled)
            addFlag(subscriptions, DebugSubscriptions.BREEZES, BreezeDebugRenderer.enabled)

            addFlag(
                subscriptions,
                DebugSubscriptions.ENTITY_BLOCK_INTERSECTIONS,
                EntityBlockIntersectionDebugRenderer.enabled
            )

            addFlag(subscriptions, DebugSubscriptions.ENTITY_PATHS, PathfindingRenderer.enabled)
            addFlag(subscriptions, DebugSubscriptions.GAME_EVENTS, GameEventRenderer.enabled)
            addFlag(subscriptions, DebugSubscriptions.GAME_EVENT_LISTENERS, GameEventListenerRenderer.enabled)

            addFlag(
                subscriptions,
                DebugSubscriptions.GOAL_SELECTORS,
                GoalSelectorDebugRenderer.enabled || BeeDebugRenderer.enabled
            )

            addFlag(subscriptions, DebugSubscriptions.NEIGHBOR_UPDATES, NeighborUpdatesRenderer.enabled)
            addFlag(subscriptions, DebugSubscriptions.POIS, PoiDebugRenderer.enabled)
            addFlag(subscriptions, DebugSubscriptions.RAIDS, RaidDebugRenderer.enabled)
            addFlag(subscriptions, DebugSubscriptions.STRUCTURES, StructureRenderer.enabled)
            addFlag(subscriptions, DebugSubscriptions.VILLAGE_SECTIONS, VillageSectionsDebugRenderer.enabled)
        }

        return subscriptions
    }

    fun clear() {
        remoteSubscriptions = mutableSetOf()
        dropLevel()
    }

    fun tick(gameTime: Long) {
        val newSubscriptions = requestedSubscriptions()

        if (newSubscriptions != remoteSubscriptions) {
            remoteSubscriptions = newSubscriptions
            onSubscriptionsChanged(newSubscriptions)
        }

        valuesBySubscription.forEach { (subscription, valueMaps) ->
            if (subscription.expireAfterTicks != 0) {
                valueMaps.purgeExpired(gameTime)
            }
        }
    }

    private fun onSubscriptionsChanged(newSubscriptions: MutableSet<DebugSubscription<*>>) {
        valuesBySubscription.keys.retainAll(newSubscriptions)
        initializeSubscriptions(newSubscriptions)
        connection.send(ServerboundCustomPayloadPacket(DebugPackets.C2S_SUBSCRIPTION_REQUEST.of(newSubscriptions)))
    }

    private fun initializeSubscriptions(newSubscriptions: MutableSet<DebugSubscription<*>>) {
        for (subscription in newSubscriptions) {
            valuesBySubscription.computeIfAbsent(subscription) { ValueMaps<Any>() }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <V> getValueMaps(subscription: DebugSubscription<V>): ValueMaps<V>? =
        valuesBySubscription[subscription] as ValueMaps<V>?

    private fun <K, V> getValueMap(
        subscription: DebugSubscription<V>, mapType: ValueMapType<K, V>
    ): ValueMap<K, V>? {
        val maps = getValueMaps(subscription)

        return if (maps != null) mapType.get(maps) else null
    }

    private fun <K, V> getValue(subscription: DebugSubscription<V>, key: K, type: ValueMapType<K, V>): V? =
        getValueMap(subscription, type)?.getValue(key)

    fun createDebugValueAccess(level: Level): DebugValueAccess {
        return object : DebugValueAccess {
            override fun <T> forEachChunk(subscription: DebugSubscription<T>, consumer: BiConsumer<ChunkPos, T>) =
                forEachValue(subscription, chunks(), consumer)

            override fun <T> getChunkValue(subscription: DebugSubscription<T>, chunkPos: ChunkPos): T? =
                getValue(subscription, chunkPos, chunks())

            override fun <T> forEachBlock(subscription: DebugSubscription<T>, consumer: BiConsumer<BlockPos, T>) =
                forEachValue(subscription, blocks(), consumer)

            override fun <T> getBlockValue(subscription: DebugSubscription<T>, blockPos: BlockPos): T? =
                getValue(subscription, blockPos, blocks())

            override fun <T> forEachEntity(subscription: DebugSubscription<T>, consumer: BiConsumer<Entity, T>) {
                forEachValue(subscription, entities()) { entityId, value ->
                    val entity = (level as LevelAccessor).`bc$getEntities`().get(entityId)

                    if (entity != null) {
                        consumer.accept(entity, value)
                    }
                }
            }

            override fun <T> getEntityValue(subscription: DebugSubscription<T>, entity: Entity): T? =
                getValue(subscription, entity.getUUID(), entities())

            override fun <T> forEachEvent(subscription: DebugSubscription<T>, visitor: EventVisitor<T>) {
                val values = getValueMaps(subscription)

                if (values != null) {
                    val gameTime = level.gameTime

                    for ((value, expiresAfterTime) in values.events) {
                        val remainingTicks = (expiresAfterTime - gameTime).toInt()
                        val totalLifetime = subscription.expireAfterTicks

                        visitor.accept(value, remainingTicks, totalLifetime)
                    }
                }
            }
        }
    }

    fun <T> updateChunk(gameTime: Long, chunkPos: ChunkPos, update: DebugSubUpdate<T>) =
        updateMap(gameTime, chunkPos, update, chunks())

    fun <T> updateBlock(gameTime: Long, blockPos: BlockPos, update: DebugSubUpdate<T>) =
        updateMap(gameTime, blockPos, update, blocks())

    fun <T> updateEntity(gameTime: Long, entity: Entity, update: DebugSubUpdate<T>) =
        updateMap(gameTime, entity.getUUID(), update, entities())

    fun <T> pushEvent(gameTime: Long, event: DebugSubEvent<T>) {
        val values = getValueMaps(event.subscription)

        values?.events?.add(ValueWrapper(event.value, gameTime + event.subscription.expireAfterTicks))
    }

    private fun <K, V> updateMap(gameTime: Long, key: K, update: DebugSubUpdate<V>, type: ValueMapType<K, V>) {
        val values = getValueMap(update.subscription, type)

        values?.apply(gameTime, key, update)
    }

    private fun <K, V> forEachValue(
        subscription: DebugSubscription<V>, type: ValueMapType<K, V>, consumer: BiConsumer<K, V>
    ) {
        val values = getValueMap(subscription, type)

        values?.forEach(consumer)
    }

    fun dropLevel() {
        valuesBySubscription.clear()
        initializeSubscriptions(remoteSubscriptions)
    }

    fun dropChunk(chunkPos: ChunkPos) {
        if (valuesBySubscription.isNotEmpty()) {
            for (values in valuesBySubscription.values) {
                values.dropChunkAndBlocks(chunkPos)
            }
        }
    }

    fun dropEntity(entity: Entity) {
        if (valuesBySubscription.isNotEmpty()) {
            for (values in valuesBySubscription.values) {
                values.entityValues.removeKey(entity.getUUID())
            }
        }
    }

    private class ValueMap<K, V> {
        @Suppress("JavaCollectionWithNullableTypeArgument")
        private val values = ConcurrentHashMap<K, ValueWrapper<V>>()

        fun removeValues(predicate: Predicate<ValueWrapper<V>>) {
            values.values.removeIf(predicate)
        }

        fun removeKey(key: K) {
            values.remove(key)
        }

        fun removeKeys(predicate: Predicate<K>) {
            values.keys.removeIf(predicate)
        }

        fun getValue(key: K): V? = values[key]?.value

        fun apply(gameTime: Long, key: K, update: DebugSubUpdate<V>) {
            if (update.value.isPresent) {
                values[key] = ValueWrapper(update.value.get(), gameTime + update.subscription.expireAfterTicks)
            } else {
                values.remove(key)
            }
        }

        fun forEach(output: BiConsumer<K, V>) = values.forEach { (k, v) -> output.accept(k, v.value) }
    }

    private fun interface ValueMapType<K, V> {
        fun get(maps: ValueMaps<V>): ValueMap<K, V>?
    }

    private class ValueMaps<V> {
        val chunkValues = ValueMap<ChunkPos, V>()
        val blockValues = ValueMap<BlockPos, V>()
        val entityValues = ValueMap<UUID, V>()

        val events = mutableListOf<ValueWrapper<V>>()

        fun purgeExpired(gameTime: Long) {
            val expiredPredicate: Predicate<ValueWrapper<V>> = Predicate { it.hasExpired(gameTime) }

            chunkValues.removeValues(expiredPredicate)
            blockValues.removeValues(expiredPredicate)
            entityValues.removeValues(expiredPredicate)
            events.removeIf(expiredPredicate)
        }

        fun dropChunkAndBlocks(chunkPos: ChunkPos) {
            chunkValues.removeKey(chunkPos)
            blockValues.removeKeys(chunkPos::containsPos)
        }
    }

    @JvmRecord
    private data class ValueWrapper<T>(val value: T, val expiresAfterTime: Long) {
        fun hasExpired(gameTime: Long) = expiresAfterTime != NO_EXPIRY && gameTime >= expiresAfterTime

        companion object {
            private const val NO_EXPIRY = -1L
        }
    }

    companion object {
        private fun addFlag(
            output: MutableSet<DebugSubscription<*>>, subscription: DebugSubscription<*>, flag: Boolean
        ) {
            if (flag) {
                output.add(subscription)
            }
        }

        private fun <T> entities(): ValueMapType<UUID, T> = ValueMapType { it.entityValues }
        private fun <T> blocks(): ValueMapType<BlockPos, T> = ValueMapType { it.blockValues }
        private fun <T> chunks(): ValueMapType<ChunkPos, T> = ValueMapType { it.chunkValues }
    }
}