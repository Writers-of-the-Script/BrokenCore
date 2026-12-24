@file:JvmName("AabbUtil")

package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.*
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.round
import kotlin.math.roundToInt

val AABB.sizeBox get() = Vec3(xsize, ysize, zsize)

@OptIn(ExperimentalContracts::class)
fun AABB.forEachCorner(consumer: (pos: Vector3d) -> Unit) {
    kotlin.contracts.contract {
        callsInPlace(consumer, InvocationKind.AT_LEAST_ONCE)
    }
    consumer.invoke(Vector3d(minX, minY, minZ))
    consumer.invoke(Vector3d(maxX, maxY, maxZ))
    consumer.invoke(Vector3d(maxX, minY, minZ))
    consumer.invoke(Vector3d(minX, maxY, minZ))
    consumer.invoke(Vector3d(minX, minY, maxZ))
    consumer.invoke(Vector3d(maxX, maxY, minZ))
    consumer.invoke(Vector3d(minX, maxY, maxZ))
    consumer.invoke(Vector3d(maxX, minY, maxZ))
}

fun AABB.toScreenRect(
    modelMatrix: Matrix4f,
    projectionMatrix: Matrix4f,
    cameraQuaternion: Quaternionf,
    screenWidth: Int,
    screenHeight: Int
): ScreenRectangle {
    var minX = Int.MAX_VALUE
    var minY = Int.MAX_VALUE
    var maxX = Int.MIN_VALUE
    var maxY = Int.MIN_VALUE

    forEachCorner { vert ->
        Matrix4d(modelMatrix).scale(-1.0).transformPosition(vert)
        vert.rotate(Quaterniond(cameraQuaternion))

        val result = Matrix4d(projectionMatrix).project(vert, intArrayOf(0, 0, screenWidth, screenHeight), Vector3d())

        minX = result.x.roundToInt().coerceAtMost(minX)
        minY = result.y.roundToInt().coerceAtMost(minX)
        maxX = result.x.roundToInt().coerceAtLeast(minX)
        maxY = result.y.roundToInt().coerceAtLeast(minX)
    }

    return ScreenRectangle(minX, minY, maxX - minX, maxY - minY)
}

fun AABB.move(vec: Vector3d): AABB = move(vec.x, vec.y, vec.z)

val AABB.truncBox
    get() = BoundingBox(
        minX.toInt(),
        minY.toInt(),
        minZ.toInt(),
        maxX.toInt(),
        maxY.toInt(),
        maxZ.toInt(),
    )
val AABB.roundBox
    get() = BoundingBox(
        round(minX).toInt(),
        round(minY).toInt(),
        round(minZ).toInt(),
        round(maxX).toInt(),
        round(maxY).toInt(),
        round(maxZ).toInt(),
    )
val AABB.floorBox
    get() = BoundingBox(
        floor(minX).toInt(),
        floor(minY).toInt(),
        floor(minZ).toInt(),
        floor(maxX).toInt(),
        floor(maxY).toInt(),
        floor(maxZ).toInt(),
    )
val AABB.ceilBox
    get() = BoundingBox(
        ceil(minX).toInt(),
        ceil(minY).toInt(),
        ceil(minZ).toInt(),
        ceil(maxX).toInt(),
        ceil(maxY).toInt(),
        ceil(maxZ).toInt(),
    )

fun AABB.eyeCenter(entity: Entity): Vec3 {
    val eyeHeight = entity.getEyeHeight(entity.pose)
    return bottomCenter.add(0.0, eyeHeight.toDouble(), 0.0)
}

fun AABB.contains(other: AABB): Boolean {
    return other.maxX <= maxX && other.maxY <= maxY && other.maxZ <= maxZ && other.minX >= minX && other.minY >= minY && other.minZ >= minZ
}
fun AABB.contains(pos: BlockPos) = contains(
    pos.x.toDouble(),
    pos.y.toDouble(),
    pos.z.toDouble()
)


val AABB.volume: Double
    get() = xsize * ysize * zsize

fun AABB.rayCheck(intersection: RayAabIntersection) = intersection.test(
    minX.toFloat(), minY.toFloat(), minZ.toFloat(),
    maxX.toFloat(), maxY.toFloat(), maxZ.toFloat(),
)


fun AABB.rayIntersection(from: Vec3, dir: Vec3): Pair<Vec3, Vec3>? {
    val result = Vector2d()
    val pass = Intersectiond.intersectRayAab(
        from.toVector3d(),
        dir.toVector3d(),
        minPosition.toVector3d(),
        maxPosition.toVector3d(),
        result
    )
    if (!pass) return null
    return from.add(dir.scale(result.x)) to from.add(dir.scale(result.y))
}
