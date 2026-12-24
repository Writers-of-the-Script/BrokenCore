@file:JvmName("PositionUtil") @file:JvmMultifileClass
package net.thebrokenscript.brokencore.api.dsl

import net.minecraft.core.Direction
import net.thebrokenscript.brokencore.api.global.toDegrees
import net.thebrokenscript.brokencore.api.global.toRadians
import org.joml.Vector2d
import org.joml.Vector2f
import org.joml.Vector3d
import org.joml.Vector3f
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

fun Vector2d.pitchYawDegToUnit(): Vector3d {
    val pitchRad = Math.toRadians(x)
    val yawRad = Math.toRadians(y)
    val x = -sin(yawRad) * cos(pitchRad)
    val y = -sin(pitchRad)
    val z = cos(yawRad) * cos(pitchRad)
    return Vector3d(x, y, z)
}

fun Vector3d.unitToPitchYaw(): Vector2d {
    val pitch = Math.toDegrees(-asin(y))
    val yaw = Math.toDegrees(atan2(-x, z))
    return Vector2d(pitch, yaw)
}

fun Vector2f.pitchYawDegToUnit(): Vector3f {
    val pitchRad = x.toRadians
    val yawRad = y.toRadians
    val x = -sin(yawRad) * cos(pitchRad)
    val y = -sin(pitchRad)
    val z = cos(yawRad) * cos(pitchRad)
    return Vector3f(x, y, z)
}

fun Vector3f.unitToPitchYawRad(): Vector2f {
    val pitch = (-asin(y) * PI * 0.5).toFloat()
    val yaw = (atan2(-x, z))
    return Vector2f(pitch, yaw)
}

fun Vector3f.unitToPitchYaw(): Vector2f {
    val pitch = (-asin(y)).toDegrees
    val yaw = (atan2(-x, z)).toDegrees
    return Vector2f(pitch, yaw)
}

/**
 * @return a pair ordered by the axis' alphabetical smallest going first and largest second
 */
fun Vector3f.orthoUnitVectors(axis: Direction.Axis): Pair<Vector3f, Vector3f> {
    val orthoRef = when(axis) {
        Direction.Axis.X -> Vector3f(this).rotateY(1.5708f)
        Direction.Axis.Y, Direction.Axis.Z -> Vector3f(this).rotateX(1.5708f)
    }
    val a = (Vector3f(orthoRef).cross(this)).normalize()
    val b = (Vector3f(a).cross(this)).normalize()
    return b to a
}

/**
 * @return a pair ordered by the axis' alphabetical smallest going first and largest second
 */
fun Vector3d.orthoUnitVectors(axis: Direction.Axis): Pair<Vector3d, Vector3d> {
    val orthoRef = when(axis) {
        Direction.Axis.X -> Vector3d(this).rotateY(1.5708)
        Direction.Axis.Y, Direction.Axis.Z -> Vector3d(this).rotateX(1.5708)
    }
    val a = (Vector3d(orthoRef).cross(this)).normalize()
    val b = (Vector3d(a).cross(this)).normalize()
    return b to a
}