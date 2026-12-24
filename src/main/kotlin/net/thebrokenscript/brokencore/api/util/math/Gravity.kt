package net.thebrokenscript.brokencore.api.util.math

import org.joml.Quaterniond
import org.joml.Vector3d
import kotlin.math.ulp


object Gravity {
    private val MIN_ULP = 0.0.ulp // we hate zero division here
    private const val G: Double = 6.67430e-11 // irl gravitational constant
    private val UP = Vector3d(0.0, 1.0, 0.0)

    @JvmStatic
    @JvmOverloads
    fun getAttraction(massA: Double, massB: Double, distance: Double, gConst: Double = G) =
        gConst * (massA * massB) / (distance * distance + MIN_ULP)

    @JvmStatic
    fun getGravityAtAltitude(gravity: Double, altitudeMeters: Double, radius: Double): Double {
        val ratio = radius / (radius + altitudeMeters + MIN_ULP)
        return gravity * (ratio * ratio)
    }

    @JvmStatic
    @JvmOverloads
    fun getGravityVector(targetPos: Vector3d, bodyPos: Vector3d, bodyMass: Double, gConst: Double = G): Vector3d {
        val direction = Vector3d()
        direction.sub(bodyPos, targetPos)
        val distanceSquared = direction.lengthSquared()
        if (distanceSquared == 0.0) return Vector3d(0.0, 0.0, 0.0)
        val accelerationMagnitude = (gConst * bodyMass) / (distanceSquared + MIN_ULP)
        direction.normalize()
        direction.mul(accelerationMagnitude)
        return direction
    }

    @JvmStatic
    @JvmOverloads
    fun getGravityQuaternion(targetPos: Vector3d, bodyPos: Vector3d, bodyMass: Double, gConst: Double = G): Quaterniond =
        Quaterniond().identity().lookAlong(getGravityVector(targetPos, bodyPos, bodyMass, gConst), UP)

}