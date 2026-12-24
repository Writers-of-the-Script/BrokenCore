package net.thebrokenscript.brokencore.api.collision

import org.joml.Intersectiond
import org.joml.Vector3d

@JvmInline
value class Plane(private val normal: Vector3d) {
    fun getPointSide(p: Vector3d, planePosition: Vector3d = ZERO, epsilon: Double = 1e-5): Side {
        val dot = Vector3d(normal).dot(Vector3d(p).sub(planePosition))
        return if (dot > epsilon) Side.FRONT
        else if (dot < -epsilon) Side.BACK
        else Side.ON
    }

    fun getPointDistance(p: Vector3d, planePosition: Vector3d = ZERO): Double {
        val p = Vector3d(p).sub(planePosition)
        return Intersectiond.distancePointPlane(
            p.x,p.y,p.z,
            normal.x, normal.y, normal.z,
            0.0
        )
    }

    fun raycast(from: Vector3d, facingNormal: Vector3d, planePosition: Vector3d = ZERO, epsilon: Double = 0.0001): Vector3d? {
        val from = Vector3d(from).sub(planePosition)
        val t = Intersectiond.intersectRayPlane(
            from.x, from.y, from.z,
            facingNormal.x, facingNormal.y, facingNormal.z,
            normal.x, normal.y, normal.z,
            0.0, epsilon
        )
        if (t < 0.0) return null
        return Vector3d(facingNormal).mul(t).add(from)
    }

    fun raycast(from: Vector3d, to: Vector3d, planePosition: Vector3d = ZERO): Vector3d? {
        val from = Vector3d(from).sub(planePosition)
        val to = Vector3d(to).sub(planePosition)
        val result = Vector3d()
        val valid = Intersectiond.intersectLineSegmentPlane(
            from.x, from.y, from.z,
            to.x, to.y, to.z,
            normal.x, normal.y, normal.z,
            0.0, result
        )
        return if (valid) result else null
    }

    fun closestPoint(p: Vector3d, planePosition: Vector3d = ZERO): Vector3d =
        Vector3d(p).sub(planePosition).mul(normal)

    enum class Side {
        FRONT,
        BACK,
        ON
    }

    private companion object Constants {
        @JvmStatic
        val ZERO = Vector3d(0.0)
    }

}