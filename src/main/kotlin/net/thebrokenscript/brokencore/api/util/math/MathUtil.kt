package net.thebrokenscript.brokencore.api.util.math

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.client.util.Billboarder
import net.thebrokenscript.brokencore.api.client.util.ClientMixinBridge.worldProjectionMatrix
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.api.dsl.rayCast
import net.thebrokenscript.brokencore.api.dsl.toFloat
import net.thebrokenscript.brokencore.api.dsl.toVec3
import net.thebrokenscript.brokencore.api.dsl.unitToPitchYaw
import net.thebrokenscript.brokencore.api.util.cursorPos
import org.joml.Intersectionf
import org.joml.Matrix4f
import org.joml.RayAabIntersection
import org.joml.Vector2d
import org.joml.Vector2f
import org.joml.Vector3d
import org.joml.Vector3f
import java.lang.Math
import kotlin.math.*

const val LOG10_MAX_FLOAT = 38.53184
const val LOG10_MAX_DOUBLE = 308.25471555991675

fun lerpf(delta: Number, start: Number, end: Number) =
    start.toFloat() + delta.toFloat() * (end.toFloat() - start.toFloat())

fun lerpf(delta: Float, start: Number, end: Number) =
    start.toFloat() + delta * (end.toFloat() - start.toFloat())

fun lerpd(delta: Float, start: Number, end: Number) =
    start.toDouble() + delta * (end.toDouble() - start.toDouble())

fun lerpi(delta: Float, start: Number, end: Number) =
    (start.toInt() + delta * (end.toInt() - start.toInt())).toInt()

fun lerpl(delta: Float, start: Number, end: Number) =
    (start.toLong() + delta * (end.toLong() - start.toLong())).toLong()

fun lerps(delta: Float, start: Number, end: Number) =
    (start.toShort() + delta * (end.toShort() - start.toShort())).toInt().toShort()

fun lerpb(delta: Float, start: Number, end: Number) =
    (start.toByte() + delta * (end.toByte() - start.toByte())).toInt().toByte()

fun logMaxF(base: Number) = log(Float.MAX_VALUE, base.toFloat())
fun logMaxD(base: Number) = log(Double.MAX_VALUE, base.toDouble())
fun log10delta(x: Double) = log10(x) / LOG10_MAX_DOUBLE
fun log10delta(x: Float) = log10(x) / LOG10_MAX_FLOAT

fun pullRotation(
    fromYaw: Double,
    fromPitch: Double,
    fromPos: Vector3d,
    toPos: Vector3d,
    aggressiveness: Double
) : Vector2d {
    val d = log10delta(max(aggressiveness + 1.0, 1.0))
    val py = Vector3d(toPos).sub(fromPos).normalize().unitToPitchYaw()
    val y = Mth.rotLerp(d, fromYaw, py.y)
    val p = Mth.clamp(Mth.lerp(d, fromPitch, py.x), -90.0, 90.0)
    return Vector2d(y, p)
}


@Suppress("UNCHECKED_CAST")
fun <T : Number> lerpN(delta: Float, start: T, end: T): T {
    return when (start) {
        is Int -> lerpi(delta, start, end)
        is Long -> lerpl(delta, start, end)
        is Float -> lerpf(delta, start, end)
        is Double -> lerpd(delta, start, end)
        is Short -> lerps(delta, start, end)
        is Byte -> lerpb(delta, start, end)
        else -> throw RuntimeException("Unknown number class ${start.javaClass}")
    } as T
}

@Suppress("UNCHECKED_CAST")
fun <T : Number> absN(n: T): T {
    return when (n) {
        is Int -> abs(n)
        is Long -> abs(n)
        is Float -> abs(n)
        is Double -> abs(n)
        is Short -> abs(n.toInt()).toShort()
        is Byte -> abs(n.toInt()).toByte()
        else -> throw RuntimeException("Unknown number class ${n.javaClass}")
    } as T
}

@Suppress("UNCHECKED_CAST")
operator fun <T : Number> T.rem(n: T): T {
    return when (n) {
        is Int -> this.toInt() % n.toInt()
        is Long -> this.toLong() % n.toLong()
        is Float -> this.toFloat() % n.toFloat()
        is Double -> this.toDouble() % n.toDouble()
        is Short -> (this.toInt() % n.toInt()).toShort()
        is Byte -> (this.toInt() % n.toInt()).toByte()
        else -> throw RuntimeException("Unknown number class ${n.javaClass}")
    } as T
}

@Suppress("UNCHECKED_CAST")
operator fun <T : Number> T.unaryMinus(): T {
    return when (this) {
        is Int -> -this
        is Long -> -this.toLong()
        is Float -> -this.toFloat()
        is Double -> -this.toDouble()
        is Short -> -this
        is Byte -> -this
        else -> throw RuntimeException("Unknown number class $javaClass")
    } as T
}

@Suppress("UNCHECKED_CAST")
operator fun <T : Number> T.times(n: T): T {
    return when (n) {
        is Int -> this.toInt() * n.toInt()
        is Long -> this.toLong() * n.toLong()
        is Float -> this.toFloat() * n.toFloat()
        is Double -> this.toDouble() * n.toDouble()
        is Short -> (this.toInt() * n.toInt()).toShort()
        is Byte -> (this.toInt() * n.toInt()).toByte()
        else -> throw RuntimeException("Unknown number class ${n.javaClass}")
    } as T
}

@Suppress("UNCHECKED_CAST")
operator fun <T : Number> T.minus(n: T): T {
    return when (n) {
        is Int -> this.toInt() - n.toInt()
        is Long -> this.toLong() - n.toLong()
        is Float -> this.toFloat() - n.toFloat()
        is Double -> this.toDouble() - n.toDouble()
        is Short -> (this.toInt() - n.toInt()).toShort()
        is Byte -> (this.toInt() - n.toInt()).toByte()
        else -> throw RuntimeException("Unknown number class ${n.javaClass}")
    } as T
}

@Suppress("UNCHECKED_CAST")
operator fun <T : Number> T.plus(n: T): T {
    return when (n) {
        is Int -> this.toInt() + n.toInt()
        is Long -> this.toLong() + n.toLong()
        is Float -> this.toFloat() + n.toFloat()
        is Double -> this.toDouble() + n.toDouble()
        is Short -> (this.toInt() + n.toInt()).toShort()
        is Byte -> (this.toInt() + n.toInt()).toByte()
        else -> throw RuntimeException("Unknown number class ${n.javaClass}")
    } as T
}

@Suppress("UNCHECKED_CAST")
operator fun <T : Number> T.div(n: T): T {
    return when (n) {
        is Int -> this.toInt() / n.toInt()
        is Long -> this.toLong() / n.toLong()
        is Float -> this.toFloat() / n.toFloat()
        is Double -> this.toDouble() / n.toDouble()
        is Short -> (this.toInt() / n.toInt()).toShort()
        is Byte -> (this.toInt() / n.toInt()).toByte()
        else -> throw RuntimeException("Unknown number class ${n.javaClass}")
    } as T
}

fun screenPosToWorldPos(x: Number, y: Number, projMat: Matrix4f = MC.worldProjectionMatrix) =
    screenPosToWorldPosAndDir(x, y, projMat).second

fun screenPosToWorldDir(x: Number, y: Number, projMat: Matrix4f = MC.worldProjectionMatrix) =
    screenPosToWorldPosAndDir(x, y, projMat).first

fun screenPosToWorldPosAndDir(
    x: Number,
    y: Number,
    projMat: Matrix4f = MC.worldProjectionMatrix
): Pair<Vector3f, Vector3f> {
    val w = MC.window.width
    val h = MC.window.height
    val dims = intArrayOf(0, 0, w, h)
    val x = x.toFloat()
    val y = y.toFloat()
    val dir = Vector3f()
    val pos = Vector3f()
    projMat.unprojectRay(x, y, dims, pos, dir)
    return dir to pos
}


fun getCursorWorldPos(projMat: Matrix4f = MC.worldProjectionMatrix): Vector3f {
    val cursorPos = cursorPos
    return screenPosToWorldPos(cursorPos.x, cursorPos.y, projMat)
}

fun getCursorWorldDir(projMat: Matrix4f = MC.worldProjectionMatrix): Vector3f {
    val cursorPos = cursorPos
    return screenPosToWorldDir(cursorPos.x, cursorPos.y, projMat)
}

fun getCursorWorldDirAndPos(projMat: Matrix4f = MC.worldProjectionMatrix): Pair<Vector3f, Vector3f> {
    val cursorPos = cursorPos
    return screenPosToWorldPosAndDir(cursorPos.x, cursorPos.y, projMat)
}

data class VoxelShapeHitResult(
    val origin: Vector3f,
    val dir: Vector3f,
    val hitPos: Vector3f,
    val face: Direction,
)

fun VoxelShape.rayCastAtCursor(distance: Number, blockPos: BlockPos = BlockPos(0, 0, 0)): VoxelShapeHitResult? {
    var hitResult: VoxelShapeHitResult? = null
    val dirPos = getCursorWorldDirAndPos()
    val intersection = RayAabIntersection()
    val start = dirPos.second
    val end =
        dirPos.second
            .toVec3()
            .add(dirPos.first.toVec3().multiply(distance.toDouble(), distance.toDouble(), distance.toDouble()))
    intersection.set(dirPos.second.x, dirPos.second.y, dirPos.second.z, dirPos.first.x, dirPos.first.y, dirPos.first.z)
    forAllBoxes { d, d1, d2, d3, d4, d5 ->
        if (intersection.test(d.toFloat(), d1.toFloat(), d2.toFloat(), d3.toFloat(), d4.toFloat(), d5.toFloat())) {
            Shapes.box(d, d1, d2, d3, d4, d5).clip(start.toVec3(), end, blockPos)?.let { result ->
                val nearFar = Vector2f()
                val mn = Vector3f(d.toFloat(), d1.toFloat(), d2.toFloat())
                val mx = Vector3f(d3.toFloat(), d4.toFloat(), d5.toFloat())
                Intersectionf.intersectRayAab(start, Vector3f(dirPos.first), mx, mn, nearFar)
                val hitPos = Vector3f(start).add(Vector3f(dirPos.first).mul(nearFar.x))
                hitResult = VoxelShapeHitResult(
                    Vector3f(start),
                    Vector3f(dirPos.first),
                    hitPos,
                    result.direction
                )
                return@forAllBoxes
            }
        }
    }
    return hitResult
}

fun ClientLevel.rayCastAtCursor(distance: Number = MC.player!!.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE)): BlockHitResult {
    val dirPos = getCursorWorldDirAndPos()
    val end = dirPos.first.mul(distance.toFloat())
    return rayCast(dirPos.second.toVec3(), end.toVec3())
}


fun pointInsideOval(
    x: Number,
    y: Number,
    originX: Number,
    originY: Number,
    horizontalRadius: Number,
    verticalRadius: Number
): Boolean {
    val x = x.toDouble()
    val y = y.toDouble()
    val oX = originX.toDouble()
    val oY = originY.toDouble()
    val h = horizontalRadius.toDouble().pow(2)
    val v = verticalRadius.toDouble().pow(2)
    return (x - oX).pow(2) / h + (y - oY).pow(2) / v <= 1.0
}

fun <T> T.clamp(min: T, max: T) where T : Comparable<T> = if (this < min) min else if (this > max) max else this


fun getAngleTo(from: Vector2f, to: Vector2f): Float {
    val n = 270 - (atan2((from.y - to.y).toDouble(), (from.x - to.x).toDouble())) * 180 / Math.PI
    return (n % 360).toFloat()
}

//region Base Number Functions
//region Wrap
/**
 * Wraps the given value around a range defined by min (inclusive) and max (exclusive).
 * @param value The value to wrap.
 * @param min   The minimum value of the range (inclusive).
 * @param max   The maximum value of the range (exclusive).
 * @return The wrapped value within the [min, max] range.
 */
fun wrap(value: Int, min: Number, max: Number): Int {
    val (mi, mx) = Pair(min.toInt(), max.toInt() - min.toInt())
    val range = mx - mi
    if (range == 0) return mi
    var wrappedValue = (value - mi) % range
    if (wrappedValue < 0) wrappedValue += range
    return wrappedValue + mi
}

/**
 * Wraps the given value around a range defined by min (inclusive) and max (exclusive).
 * @param value The value to wrap.
 * @param min   The minimum value of the range (inclusive).
 * @param max   The maximum value of the range (exclusive).
 * @return The wrapped value within the [min, max] range.
 */
fun wrap(value: Double, min: Number, max: Number): Double {
    val (mi, mx) = Pair(min.toDouble(), max.toDouble() - min.toDouble())
    val range = mx - mi
    if (range == 0.0) return mi
    var wrappedValue = (value - mi) % range
    if (wrappedValue < 0.0) wrappedValue += range
    return wrappedValue + mi
}

/**
 * Wraps the given value around a range defined by min (inclusive) and max (exclusive).
 * @param value The value to wrap.
 * @param min   The minimum value of the range (inclusive).
 * @param max   The maximum value of the range (exclusive).
 * @return The wrapped value within the [min, max] range.
 */
fun wrap(value: Float, min: Number, max: Number): Float {
    val (mi, mx) = Pair(min.toFloat(), max.toFloat() - min.toFloat())
    val range = mx - mi
    if (range == 0f) return mi
    var wrappedValue = (value - mi) % range
    if (wrappedValue < 0) wrappedValue += range
    return wrappedValue + mi
}

/**
 * Wraps the given value around a range defined by min (inclusive) and max (exclusive).
 * @param value The value to wrap.
 * @param min   The minimum value of the range (inclusive).
 * @param max   The maximum value of the range (exclusive).
 * @return The wrapped value within the [min, max] range.
 */
fun wrap(value: Long, min: Number, max: Number): Long {
    val (mi, mx) = Pair(min.toLong(), max.toLong() - min.toLong())
    val range = mx - mi
    if (range == 0L) return mi
    var wrappedValue = (value - mi) % range
    if (wrappedValue < 0L) wrappedValue += range
    return wrappedValue + mi
}

//endregion
//endregion
