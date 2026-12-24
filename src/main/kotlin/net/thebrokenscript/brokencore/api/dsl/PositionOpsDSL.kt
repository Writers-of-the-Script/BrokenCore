@file:JvmName("PositionUtil")
@file:JvmMultifileClass

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.world.phys.Vec3
import org.joml.Vector3f
import org.joml.Vector3i

val Vec3.norm: Vec3 get() = normalize()

operator fun Vec3.plus(other: Vec3): Vec3 = add(other.x, other.y, other.z)
operator fun Vec3.minus(other: Vec3): Vec3 = subtract(other.x, other.y, other.z)
operator fun Vec3.times(other: Number): Vec3 = scale(other.toDouble())
operator fun Vec3.div(other: Number): Vec3 = scale(1.0 / other.toDouble())
operator fun Vec3.unaryMinus(): Vec3 = scale(-1.0)
operator fun Vec3.times(other: Vec3): Vec3 = multiply(other)

fun Vec3.plus(x: Number, y: Number, z: Number): Vec3 = add(x.toDouble(), y.toDouble(), z.toDouble())
fun Vec3.above(value: Number = 1): Vec3 = add(x, y + value.toDouble(), z)

fun Vec3i.max(other: Vec3i) = if (this > other) this else other
fun Vec3i.min(other: Vec3i) = if (this < other) this else other

val Vector3f.norm: Vector3f get() = normalize()

operator fun Vector3f.plus(other: Vector3f): Vector3f = add(other, Vector3f())
operator fun Vector3f.minus(other: Vector3f): Vector3f = sub(other, Vector3f())
operator fun Vector3f.times(other: Number): Vector3f = mul(other.toFloat(), Vector3f())
operator fun Vector3f.div(other: Number): Vector3f = mul(1.0f / other.toFloat(), Vector3f())
operator fun Vector3f.unaryMinus(): Vector3f = negate(Vector3f())
operator fun Vector3f.times(other: Vector3f): Vector3f = mul(other, Vector3f())

fun Vector3i.sum() = x + y + z

fun BlockPos.isZero() = x == 0 && y == 0 && z == 0
fun BlockPos.sum() = x + y + z
fun BlockPos.negate() = BlockPos(-x, -y, -z)
