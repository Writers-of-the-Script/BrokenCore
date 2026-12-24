@file:JvmName("PositionUtil") @file:JvmMultifileClass

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.SectionPos
import net.minecraft.core.Vec3i
import net.minecraft.util.Mth
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import org.joml.Math
import org.joml.Vector3d
import org.joml.Vector3f
import org.joml.Vector3fc
import kotlin.math.roundToInt
fun v3(x: Number, y: Number, z: Number): Vector3f = Vector3f(x.toFloat(), y.toFloat(), z.toFloat())
fun nv3(x: Number, y: Number, z: Number): Vector3f = Vector3f(x.toFloat(), y.toFloat(), z.toFloat()).normalize()


fun Vector3fc.horizDist(other: Vec3) =
    Mth.sqrt(Mth.square(other.x.toFloat() - x()) + Mth.square(other.y.toFloat() + y()))

fun Vector3f.normalFacing(other: Vector3f): Vector3f = Vector3f(other).sub(this).normalize()

fun Vector3f.center(max: Vector3f): Vector3f {
    return Vector3f(
        Mth.lerp(0.5f, x, max.x), Mth.lerp(0.5f, y, max.y), Mth.lerp(0.5f, z, max.z)
    )
}

fun Vector3f.rotatedAroundX(centerX: Float, rotationDeg: Float): Vector3f {
    val rot = org.joml.Math.toRadians(rotationDeg.toDouble()).toFloat()
    val newVec = Vector3f(this)
    newVec.add(centerX, 0f, 0f)
    newVec.rotateX(rot)
    newVec.sub(centerX, 0f, 0f)
    return newVec
}

fun Vector3f.rotatedAroundY(centerY: Float, rotationDeg: Float): Vector3f {
    val rot = org.joml.Math.toRadians(rotationDeg.toDouble()).toFloat()
    val newVec = Vector3f(this)
    newVec.add(0f, centerY, 0f)
    newVec.rotateY(rot)
    newVec.sub(0f, centerY, 0f)
    return newVec
}

fun Vector3f.rotatedAroundZ(centerZ: Float, rotationDeg: Float): Vector3f {
    val rot = Math.toRadians(rotationDeg.toDouble()).toFloat()
    val newVec = Vector3f(this)
    newVec.add(0f, 0f, centerZ)
    newVec.rotateZ(rot)
    newVec.sub(0f, 0f, centerZ)
    return newVec
}

fun Vector3f.rotatedAround(center: Vector3f, rotationDeg: Vector3f): Vector3f {
    return this
        .rotatedAroundX(center.x, rotationDeg.x)
        .rotatedAroundY(center.y, rotationDeg.y)
        .rotatedAroundZ(center.z, rotationDeg.z)
}

val Vector3f.asScaleIsVisible: Boolean
    get() = run {
        var i = 0
        if (x != 0f) i += 1
        if (y != 0f) i += 1
        if (z != 0f) i += 1
        return i > 1
    }

fun Vector3d.normalFacing(other: Vector3d): Vector3d = Vector3d(other).sub(this).normalize()

fun ChunkPos.floorDiv(factor: Number) = ChunkPos(x.floorDiv(factor.toInt()), z.floorDiv(factor.toInt()))

operator fun ChunkPos.times(other: Number) =
    ChunkPos((x * other.toFloat()).roundToInt(), (z * other.toFloat()).roundToInt())

infix fun ChunkPos.overBy(other: Number) =
    ChunkPos((x + other.toFloat()).roundToInt(), (z + other.toFloat()).roundToInt())

fun Vec2.lerp(other: Vec2, delta: Float) = Vec2(Mth.lerp(delta, x, other.x), Mth.lerp(delta, y, other.y))

fun BlockPos.offset(dir: Direction, amount: Int = 1): BlockPos {
    return offset(dir.normal.multiply(amount))
}
val encasingBlockOffsets = listOf(
    BlockPos(-1, -1, -1),
    BlockPos(-1, -1, 0),
    BlockPos(-1, -1, 1),
    BlockPos(0, -1, -1),
    BlockPos(0, -1, 0),
    BlockPos(0, -1, 1),
    BlockPos(1, -1, -1),
    BlockPos(1, -1, 0),
    BlockPos(1, -1, 1),
    BlockPos(-1, 0, -1),
    BlockPos(-1, 0, 0),
    BlockPos(-1, 0, 1),
    BlockPos(0, 0, -1),
    BlockPos(0, 0, 1),
    BlockPos(1, 0, -1),
    BlockPos(1, 0, 0),
    BlockPos(1, 0, 1),
    BlockPos(-1, 1, -1),
    BlockPos(-1, 1, 0),
    BlockPos(-1, 1, 1),
    BlockPos(0, 1, -1),
    BlockPos(0, 1, 0),
    BlockPos(0, 1, 1),
    BlockPos(1, 1, -1),
    BlockPos(1, 1, 0),
    BlockPos(1, 1, 1),
)


inline fun BlockPos.forEachEncasing(consumer: (BlockPos) -> Unit) = encasingBlockOffsets.forEach {
    consumer(offset(it))
}

fun Vec3.closestPointOnLineSegment(a: Vec3, b: Vec3): Vec3 {
    if (a == b) return a
    val v = b.subtract(a)
    val w = subtract(a)
    val dist = v.dot(v)
    val t = Math.clamp(0.0, 1.0, w.dot(v) / dist)
    return a + (v.multiply(t, t, t))
}

fun Vec3.distanceToLineSegmentSqr(a: Vec3, b: Vec3): Double {
    if (a == b) return distanceToSqr(a)
    return closestPointOnLineSegment(a, b).distanceToSqr(this)
}

fun Vec3.distanceToLineSegment(a: Vec3, b: Vec3): Double {
    if (a == b) return distanceTo(a)
    return closestPointOnLineSegment(a, b).distanceTo(this)
}



fun <T: Collection<Vector3d>> T.distSort(from: Vector3d) = sortedBy {
    it.distanceSquared(from)
}
fun <T: Collection<Vector3f>> T.distSort(from: Vector3f) = sortedBy {
    it.distanceSquared(from)
}
fun <T: Collection<Vec3>> T.distSort(from: Vec3) = sortedBy {
    it.distanceToSqr(from)
}

fun SectionPos.vec3i() = Vec3i(x(), y(), z())

fun Vec3(v: BlockPos) = Vec3(v.x.toDouble(), v.y.toDouble(), v.z.toDouble())
fun Vec3(v: Vec3i) = Vec3(v.x.toDouble(), v.y.toDouble(), v.z.toDouble())
fun Vec3(x: Int, y: Int, z: Int) = Vec3(x.toDouble(), y.toDouble(), z.toDouble())
fun Vec3() = Vec3(0.0, 0.0, 0.0)
fun Vec3i() = Vec3i(0, 0, 0)
