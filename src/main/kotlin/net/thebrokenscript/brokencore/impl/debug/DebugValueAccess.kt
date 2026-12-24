package net.thebrokenscript.brokencore.impl.debug

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.ChunkPos
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscription
import java.util.function.BiConsumer


interface DebugValueAccess {
    fun <T> forEachChunk(subscription: DebugSubscription<T>, consumer: BiConsumer<ChunkPos, T>)
    fun <T> getChunkValue(subscription: DebugSubscription<T>, chunkPos: ChunkPos): T?
    fun <T> forEachBlock(subscription: DebugSubscription<T>, consumer: BiConsumer<BlockPos, T>)
    fun <T> getBlockValue(subscription: DebugSubscription<T>, blockPos: BlockPos): T?
    fun <T> forEachEntity(subscription: DebugSubscription<T>, consumer: BiConsumer<Entity, T>)
    fun <T> getEntityValue(subscription: DebugSubscription<T>, entity: Entity): T?
    fun <T> forEachEvent(subscription: DebugSubscription<T>, visitor: EventVisitor<T>)

    private fun <T, A, U> mapEach(
        forEach: (sub: DebugSubscription<T>, consumer: BiConsumer<A, T>) -> Unit,
        sub: DebugSubscription<T>,
        transform: (A, T) -> U
    ): Collection<U> {
        val list = mutableListOf<U>()

        forEach(sub) { ent, value -> list.add(transform(ent, value)) }

        return list
    }

    private fun <T, A, U> flatMapEach(
        forEach: (sub: DebugSubscription<T>, consumer: BiConsumer<A, T>) -> Unit,
        sub: DebugSubscription<T>,
        transform: (A, T) -> Collection<U>
    ): Collection<U> {
        val list = mutableListOf<U>()

        forEach(sub) { ent, value -> list.addAll(transform(ent, value)) }

        return list
    }

    private fun <T, A, U> mapEachNotNull(
        forEach: (sub: DebugSubscription<T>, consumer: BiConsumer<A, T>) -> Unit,
        sub: DebugSubscription<T>,
        transform: (A, T) -> U?
    ): Collection<U> {
        val list = mutableListOf<U>()

        forEach(sub) { ent, value -> transform(ent, value)?.let(list::add) }

        return list
    }

    // chunks

    fun <T, U> mapEachChunk(subscription: DebugSubscription<T>, transform: (ChunkPos, T) -> U): Collection<U> =
        mapEach(::forEachChunk, subscription, transform)

    fun <T, U> flatMapEachChunk(
        subscription: DebugSubscription<T>, transform: (ChunkPos, T) -> Collection<U>
    ): Collection<U> = flatMapEach(::forEachChunk, subscription, transform)

    fun <T, U> mapEachChunkNotNull(subscription: DebugSubscription<T>, transform: (ChunkPos, T) -> U?): Collection<U> =
        mapEachNotNull(::forEachChunk, subscription, transform)

    // blocks

    fun <T, U> mapEachBlock(subscription: DebugSubscription<T>, transform: (BlockPos, T) -> U): Collection<U> =
        mapEach(::forEachBlock, subscription, transform)

    fun <T, U> flatMapEachBlock(
        subscription: DebugSubscription<T>, transform: (BlockPos, T) -> Collection<U>
    ): Collection<U> = flatMapEach(::forEachBlock, subscription, transform)

    fun <T, U> mapEachBlockNotNull(subscription: DebugSubscription<T>, transform: (BlockPos, T) -> U?): Collection<U> =
        mapEachNotNull(::forEachBlock, subscription, transform)

    // entities

    fun <T, U> mapEachEntity(subscription: DebugSubscription<T>, transform: (Entity, T) -> U): Collection<U> =
        mapEach(::forEachEntity, subscription, transform)

    fun <T, U> flatMapEachEntity(
        subscription: DebugSubscription<T>, transform: (Entity, T) -> Collection<U>
    ): Collection<U> = flatMapEach(::forEachEntity, subscription, transform)

    fun <T, U> mapEachEntityNotNull(subscription: DebugSubscription<T>, transform: (Entity, T) -> U?): Collection<U> =
        mapEachNotNull(::forEachEntity, subscription, transform)

    fun interface EventVisitor<T> {
        fun accept(value: T, remainingTicks: Int, totalLifetime: Int)
    }
}
