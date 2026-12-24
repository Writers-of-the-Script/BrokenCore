package net.thebrokenscript.brokencore.api.util.math
import net.thebrokenscript.brokencore.api.global.toRadians
import org.joml.Vector3d
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random


/**
 * generates a random unit vector in the direction of [coneDirectionVector] with variation in the bounds of [coneRadiusDegrees]
 *
 * @param coneRadiusDegrees cannot go above 360 or below 0
 * @param coneDirectionVector unit vector in which variation will start from
 */
class BoundedUnitVectorGenerator(val coneDirectionVector: Vector3d, coneRadiusDegrees: Double) {
    private val radiusRadians get() = coneRadiusDegrees.toRadians
    var coneRadiusDegrees : Double = coneRadiusDegrees
        set(v) {max(min(360.0, v), 0.0)}

    fun generate(): Vector3d {
        fun gen() = Random.nextDouble(coneRadiusDegrees * 0.5 / -180.0, (coneRadiusDegrees * 0.5 / 180.0)) * PI
        return Vector3d(coneDirectionVector).rotateX(gen()).rotateY(gen()).rotateZ(gen())
    }

    fun pointInCone(origin: Vector3d, point: Vector3d) = pointAngleDist(origin, point) <= radiusRadians * 0.5

    /**
     * returns angular distance in radians from [coneDirectionVector] using the angle between [origin] and [point]
     */
    fun pointAngleDist(origin: Vector3d, point: Vector3d) = angleDist(Vector3d(origin).sub(point), coneDirectionVector)

    private fun angleDist(a: Vector3d, b: Vector3d): Double {
        val magA = sqrt(a.x * a.x + a.y * a.y + a.z * a.z)
        val magB = sqrt(b.x * b.x + b.y * b.y + b.z * b.z)
        val dot = a.x * b.x + a.y * b.y + a.z * b.z
        val mag = magA * magB
        return acos(dot / mag)
    }
    companion object {
        fun randomVector() = Vector3d(0.0, 1.0, 0.0).apply {
            fun gen() = Random.nextDouble(-PI, PI)
            rotateX(gen()).rotateY(gen()).rotateZ(gen())
        }
    }

}