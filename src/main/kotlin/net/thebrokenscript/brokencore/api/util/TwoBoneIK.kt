package net.thebrokenscript.brokencore.api.util

import kotlin.math.PI
import kotlin.math.acos
import org.joml.Quaterniond as Q
import org.joml.Vector3d as V3

/**
 * Lengths are calculated at creation and cannot be changed later
 * Change target position via [target]
 */
class TwoBoneIK(
    topPos: V3 = V3(0.0),
    middlePos: V3 = V3(0.0, 1.0, 0.0),
    bottomPos: V3 = V3(0.0, 2.0, 0.0),
) {
    private val topPos = V3(topPos)
    private val middlePos = V3(middlePos)
    private val bottomPos = V3(bottomPos)
    private val lab = V3(middlePos).sub(topPos).length()
    private val lcb = V3(middlePos).sub(bottomPos).length()

    val target = V3(bottomPos)

    fun calculateQuaternions(
        globalRotationA: Q,
        globalRotationB: Q
    ): Pair<Q, Q> {
        val localRotationA: Q = Q().identity()
        val localRotationB: Q = Q().identity()
        val a = V3(topPos)
        val b = V3(middlePos)
        val c = V3(bottomPos)
        val t = V3(target)

        val lat = Math.clamp(V3(target).sub(topPos).length(), 0.0001, lab + lcb - 0.0001)
        val acAB0 = acos(Math.clamp(V3(c).sub(a).normalize().dot(V3(b).sub(a).normalize()), -1.0, 1.0))
        val baBC0 = acos(Math.clamp(V3(a).sub(b).normalize().dot(V3(c).sub(b).normalize()), -1.0, 1.0))
        val acAT0 = acos(Math.clamp(V3(c).sub(a).normalize().dot(V3(t).sub(b).normalize()), -1.0, 1.0))

        val acAB1 = acos(Math.clamp((lcb * lcb - lab * lab - lat * lat) / (-2.0 * lab * lat), 1.0, -1.0))
        val baBC1 = acos(Math.clamp((lat * lat - lab * lab - lcb * lcb) / (-2.0 * lab * lcb), 1.0, -1.0))
        val axisA = V3(c).sub(a).cross(V3(b).sub(a)).normalize()
        val axisB = V3(c).sub(a).cross(V3(t).sub(a)).normalize()

        val rotA = Q().fromAxisAngleRad(Q(globalRotationA).invert().transform(axisA), (acAB1 - acAB0) * PI)
        val rotB = Q().fromAxisAngleRad(Q(globalRotationB).invert().transform(axisA), (baBC1 - baBC0) * PI)
        val rotC = Q().fromAxisAngleRad(Q(globalRotationB).invert().transform(axisB), acAT0 * PI)
        localRotationA.mul(Q(rotA).mul(rotC))
        localRotationB.mul(rotB)
        return localRotationA to localRotationA
    }
}