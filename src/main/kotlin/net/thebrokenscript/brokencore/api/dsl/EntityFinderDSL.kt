@file:JvmName("EntityFinder")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.AbortableIterationConsumer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntitySelector
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.ServerLevelAccessor
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.level.entity.LevelEntityGetterAdapter
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.entity.MultiTypeTest
import net.thebrokenscript.brokencore.api.mixinterfaces.ServerLevelExt
import net.thebrokenscript.brokencore.api.util.math.Boxes

val ServerLevel.entities: LevelEntityGetterAdapter<Entity> get() = (this as ServerLevelExt).brokencore_getEntities()

fun <T : Entity> LevelAccessor.findClosestEntityInRange(clazz: Class<T>, base: Vec3, radius: Number): T? =
    this.findSortedEntitiesInRange(clazz, base, radius).firstOrNull()

fun LevelAccessor.findClosestPlayerInRange(base: Vec3, radius: Number): Player? =
    this.findClosestEntityInRange(Player::class.java, base, radius)

fun ServerLevelAccessor.findClosestPlayerInRange(base: Vec3, radius: Number): ServerPlayer? =
    this.findClosestEntityInRange(Player::class.java, base, radius) as? ServerPlayer

fun ServerLevelAccessor.findClosestPlayerInRange(base: BlockPos, radius: Number): ServerPlayer? =
    this.findClosestEntityInRange(Player::class.java, base.center, radius) as? ServerPlayer

fun ServerLevel.findClosestPlayerInRange(base: Vec3, radius: Number): ServerPlayer? =
    this.findClosestEntityInRange(Player::class.java, base, radius) as? ServerPlayer

fun LevelAccessor.findPlayersInRange(base: Vec3, radius: Number): List<Player> =
    this.findEntitiesInRange(Player::class.java, base, radius)

fun ServerLevelAccessor.findPlayersInRange(base: Vec3, radius: Number): List<ServerPlayer> =
    this.findEntitiesInRange(Player::class.java, base, radius).mapNotNull { it as? ServerPlayer }

fun ServerLevel.findPlayersInRange(base: Vec3, radius: Number): List<ServerPlayer> =
    this.findEntitiesInRange(Player::class.java, base, radius).mapNotNull { it as? ServerPlayer }

fun <T : Entity> LevelAccessor.findSortedEntitiesInRange(clazz: Class<T>, base: Vec3, radius: Number): List<T> =
    this.getEntitiesOfClass(
        clazz, Boxes.aabb(base, radius)
    ).stream().sorted(Comparator.comparingDouble {
        it.distanceToSqr(base)
    }).toList()

fun LevelAccessor.findSortedEntitiesInRange(
    base: Vec3, radius: Number, vararg types: Class<out Entity>
): List<Entity> = this.getEntities(
    MultiTypeTest.forClasses(*types), Boxes.aabb(base, radius), EntitySelector.NO_SPECTATORS
).stream().sorted(Comparator.comparingDouble {
    it.distanceToSqr(base)
}).toList()

inline fun <reified T : Entity> LevelAccessor.findEntitiesInRange(base: Vec3, radius: Number): List<T> =
    findEntitiesInRange(T::class.java, base, radius)

fun <T : Entity> LevelAccessor.findEntitiesInRange(clazz: Class<T>, base: Vec3, radius: Number): List<T> =
    this.getEntitiesOfClass(clazz, Boxes.aabb(base, radius))

fun <T : Entity> LevelAccessor.hasEntitiesInRange(clazz: Class<T>, base: Vec3, radius: Number): Boolean {
    if (this is ServerLevel) {
        var found = false

        this.entities.get(EntityTypeTest.forClass(clazz), Boxes.aabb(base, radius)) {
            found = true
            AbortableIterationConsumer.Continuation.ABORT
        }

        return found
    } else {
        return this.getEntitiesOfClass(clazz, Boxes.aabb(base, radius)).isNotEmpty()
    }
}

fun LevelAccessor.findEntitiesInRange(base: Vec3, radius: Number, vararg types: Class<out Entity>): List<Entity> =
    this.getEntities(
        MultiTypeTest.forClasses(*types), Boxes.aabb(base, radius), EntitySelector.NO_SPECTATORS
    )

fun LevelAccessor.hasEntitiesInRange(base: Vec3, radius: Number, vararg types: Class<out Entity>): Boolean {
    if (this is ServerLevel) {
        var found = false

        this.entities.get(MultiTypeTest.forClasses(*types), Boxes.aabb(base, radius)) {
            found = true
            AbortableIterationConsumer.Continuation.ABORT
        }

        return found
    } else {
        return this.getEntities(
            MultiTypeTest.forClasses(*types), Boxes.aabb(base, radius), EntitySelector.NO_SPECTATORS
        ).isNotEmpty()
    }
}

inline fun <reified T : Entity> LevelAccessor.hasEntitiesInRange(base: Vec3, radius: Number): Boolean =
    hasEntitiesInRange(base, radius, T::class.java)

fun LevelAccessor.hasEntitiesInRangeExcluding(
    self: Entity?, base: Vec3, radius: Number, vararg types: Class<out Entity>
): Boolean {
    if (this is ServerLevel) {
        var found = false

        this.entities.get(MultiTypeTest.forClasses(*types), Boxes.aabb(base, radius)) {
            if (self != null && it == self) {
                return@get AbortableIterationConsumer.Continuation.CONTINUE
            }

            found = true
            AbortableIterationConsumer.Continuation.ABORT
        }

        return found
    } else {
        return this.getEntities(
            MultiTypeTest.forClasses(*types), Boxes.aabb(base, radius), EntitySelector.NO_SPECTATORS
        ).any { it != self }
    }
}

fun <T : Entity> ServerLevel.hasEntities(clazz: Class<T>): Boolean {
    var found = false

    this.entities.get(EntityTypeTest.forClass(clazz)) {
        found = true
        AbortableIterationConsumer.Continuation.ABORT
    }

    return found
}

fun ServerLevel.hasEntities(vararg types: Class<out Entity>): Boolean {
    var found = false

    this.entities.get(MultiTypeTest.forClasses(*types)) {
        found = true
        AbortableIterationConsumer.Continuation.ABORT
    }

    return found
}

fun ServerLevel.hasEntities(types: Set<EntityType<*>>): Boolean {
    var found = false

    for (type in types) {
        this.entities.get(type) {
            found = true
            AbortableIterationConsumer.Continuation.ABORT
        }

        if (found) break
    }

    return found
}
