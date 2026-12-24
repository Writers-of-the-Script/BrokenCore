@file:JvmName("PositionUtil") @file:JvmMultifileClass

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.core.Vec3i
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d
import org.joml.Vector3dc
import org.joml.Vector3f
import org.joml.Vector3fc
import kotlin.math.round
import kotlin.math.ulp

val Position.joml get() = Vector3f(x().toFloat(), y().toFloat(), z().toFloat())
val Position.vec3i get() = Vec3i(x().toInt(), y().toInt(), z().toInt())
val Position.vec3d get() = Vec3(x(), y(), z())
val Position.blockPos get() = BlockPos(x().toInt(), y().toInt(), z().toInt())
val Position.centerBlockPos get() = BlockPos(
    round(x() - x().ulp),
    round(y() - y().ulp),
    round(z() - z().ulp),
)
fun Position.aabb(max: Position) = AABB(x(), y(), z(), max.x(), max.y(), max.z())

fun Vector3fc.toVec3() = Vec3(x().toDouble(), y().toDouble(), z().toDouble())
fun Vector3dc.toVec3() = Vec3(x(), y(), z())

val BlockPos.chunk get() = ChunkPos(x shr 4, z shr 4)

fun Vec3.toVector3d() = Vector3d(x, y, z)
