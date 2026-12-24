@file:JvmName("EntityTypeUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.phys.Vec3

fun <T : Entity> EntityType<T>.trySpawnOneThousand(level: Level, pos: Vec3) =
    trySpawnOneThousand(level, BlockPos.containing(pos))

fun <T : Entity> EntityType<T>.spawnOneThousand(level: ServerLevel, pos: Vec3) =
    spawnOneThousand(level, BlockPos.containing(pos))

fun <T : Entity> EntityType<T>.trySpawnOneThousand(level: Level, pos: BlockPos) {
    if (level is ServerLevel) {
        spawnOneThousand(level, pos)
    }
}

fun <T : Entity> EntityType<T>.spawnOneThousand(level: ServerLevel, pos: BlockPos) {
    repeat(1000) {
        this@spawnOneThousand.trySummon(level, pos).applyRandomRotation()
    }
}

fun <T : Entity> EntityType<T>.trySummon(level: LevelAccessor, pos: Vec3): T? =
    trySummon(level, BlockPos.containing(pos))

fun <T : Entity> EntityType<T>.trySummon(level: LevelAccessor, pos: BlockPos): T? =
    if (level is ServerLevel) spawn(level, pos, MobSpawnType.MOB_SUMMONED) else null
