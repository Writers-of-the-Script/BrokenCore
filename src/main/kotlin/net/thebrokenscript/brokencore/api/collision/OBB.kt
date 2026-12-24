package net.thebrokenscript.brokencore.api.collision

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.debug.Debuggable
import net.thebrokenscript.brokencore.api.debug.renderer.DebugArrow
import net.thebrokenscript.brokencore.api.debug.renderer.DebugBoxOutline
import net.thebrokenscript.brokencore.api.debug.renderer.DebugObbOutline
import net.thebrokenscript.brokencore.api.dsl.*
import org.joml.*
import java.util.*
import kotlin.math.absoluteValue
import kotlin.math.max
import kotlin.math.min

// more comments than usual in this class because i (still) have no idea what the fuck is going on
// because i am bad at this kind of math and i need to be able to track things because my brain no work
// i dont think i even understand half of what i added anymore :sob:

// Excellent job redstone

// :D ty
@Suppress("unused")
class OBB private constructor(
    val minX: Double,
    val minY: Double,
    val minZ: Double,
    val maxX: Double,
    val maxY: Double,
    val maxZ: Double,
    private val quaternionInternal: Quaterniond
) : Debuggable {
    override val category = "obb"
    private val debugObbOutline by lazy { DebugObbOutline(this, 1.0, 1f, 0f, 0f) }
    private val debugArrow by lazy { DebugArrow(centerInternal.toFloat(), quaternionF, scale = 0.2f) }

    constructor(
        minX: Double,
        minY: Double,
        minZ: Double,
        maxX: Double,
        maxY: Double,
        maxZ: Double,
        up: Vector3d,
    ) : this(
        minX, minY, minZ,
        maxX, maxY, maxZ,
        if (up.lengthSquared() < 1e-12) Quaterniond()
        else Quaterniond().rotationTo(Vector3d(0.0, 1.0, 0.0), Vector3d(up).normalize()),
    )

    constructor(
        minX: Double,
        minY: Double,
        minZ: Double,
        maxX: Double,
        maxY: Double,
        maxZ: Double,
    ) : this(
        minX, minY, minZ,
        maxX, maxY, maxZ,
        Quaterniond(),
    )

    constructor(aabb: AABB, up: Vector3d) : this(
        aabb.minX, aabb.minY, aabb.minZ,
        aabb.maxX, aabb.maxY, aabb.maxZ,
        up,
    )

    constructor(aabb: AABB) : this(
        aabb.minX, aabb.minY, aabb.minZ,
        aabb.maxX, aabb.maxY, aabb.maxZ,
        Quaterniond(),
    )

    // hopefully i didn't fuck this up - dom
    constructor(aabb: AABB, rotation: Quaterniondc) : this(
        aabb.minX, aabb.minY, aabb.minZ,
        aabb.maxX, aabb.maxY, aabb.maxZ,
        Quaterniond(rotation).normalize(),
    )

    private val minPosInternal = Vector3d(minX, minY, minZ)
    private val maxPosInternal = Vector3d(maxX, maxY, maxZ)
    private val sizeInternal = Vector3d(maxX - minX, maxY - minY, maxZ - minZ)
    private val halfSizeInternal = Vector3d(sizeInternal).mul(0.5)
    private val centerInternal = Vector3d(minPosInternal).add(halfSizeInternal)

    private val invQuat = quaternionInternal.invert(Quaterniond())

    // internal axes as points transformed around the quaternion
    private val xAxis = quaternionInternal.transform(Vector3d(1.0, 0.0, 0.0), Vector3d())
    private val yAxis = quaternionInternal.transform(Vector3d(0.0, 1.0, 0.0), Vector3d())
    private val zAxis = quaternionInternal.transform(Vector3d(0.0, 0.0, 1.0), Vector3d())

    // today I learned Kotlin supports scientific notation
    // 🌈✨ T H E   M O R E   Y O U   K N O W ✨🌈
    val isRotated get() = quaternionInternal.x.absoluteValue >= 1e-9 ||
        quaternionInternal.y.absoluteValue >= 1e-9 || quaternionInternal.z.absoluteValue >= 1e-9
    val isUpright get() = (yAxis.y - 1.0).absoluteValue < 1e-9

    private fun cornerAt(x: Double, y: Double, z: Double): Vector3d =
        quaternionInternal.transform(Vector3d(x, y, z).sub(centerInternal), Vector3d()).add(centerInternal)

    private fun worldToTransformedLocal(p: Vector3dc): Vector3d =
        invQuat.transform(Vector3d(p).sub(centerInternal), Vector3d())

    private val corners by lazy {
        EnumMap(
            mapOf(
                Corner.TNW to cornerAt(minX, maxY, minZ),
                Corner.TSW to cornerAt(minX, maxY, maxZ),
                Corner.TNE to cornerAt(maxX, maxY, minZ),
                Corner.TSE to cornerAt(maxX, maxY, maxZ),
                Corner.BNW to cornerAt(minX, minY, minZ),
                Corner.BSW to cornerAt(minX, minY, maxZ),
                Corner.BNE to cornerAt(maxX, minY, minZ),
                Corner.BSE to cornerAt(maxX, minY, maxZ)
            )
        )
    }

    fun toWorldSpace(pos: Vector3dc): Vector3d = quaternionInternal.transform(pos, Vector3d())
    fun fromWorldSpace(pos: Vector3dc): Vector3d = invQuat.transform(pos, Vector3d())

    fun inflate(x: Double, y: Double, z: Double) = OBB(
        minX - x, minY - y, minZ - z, maxX + x, maxY + y, maxZ + z, quaternionInternal
    )

    private fun stretch(delta: Vector3dc, sign: Double): OBB {
        val local = fromWorldSpace(delta)
        val half = Vector3d(halfSizeInternal) + (local.abs * 0.5 * sign)
        val centered = Vector3d(centerInternal) + toWorldSpace(local * (0.5 * sign))

        return OBB(
            centered.x - half.x,
            centered.y - half.y,
            centered.z - half.z,
            centered.x + half.x,
            centered.y + half.y,
            centered.z + half.z,
            quaternionInternal
        )
    }

    fun contract(x: Double, y: Double, z: Double): OBB = stretch(Vector3d(x, y, z), -1.0)
    fun expandTowards(x: Double, y: Double, z: Double): OBB = stretch(Vector3d(x, y, z), 1.0)

    fun move(x: Double, y: Double, z: Double) = OBB(
        minX + x, minY + y, minZ + z, maxX + x, maxY + y, maxZ + z, quaternionInternal
    )

    val quaternion: Quaterniondc get() = Quaterniond(quaternionInternal)
    val quaternionF: Quaternionfc get() = Quaternionf(quaternionInternal)
    val up: Vector3dc get() = Vector3d(yAxis)
    val upF: Vector3fc get() = yAxis.toFloat()
    val center: Vector3dc get() = Vector3d(centerInternal)

    private val bounds by lazy {
        val mi = Vector3d(Double.POSITIVE_INFINITY)
        val mx = Vector3d(Double.NEGATIVE_INFINITY)

        corners.values.forEach {
            mi.min(it)
            mx.max(it)
        }

        AABB(mi.toVec3(), mx.toVec3())
    }

    fun enclosingAabb(): AABB = bounds

    val minPos: Vec3 by lazy { bounds.minPosition }
    val maxPos: Vec3 by lazy { bounds.maxPosition }

    private val planes by lazy {
        EnumMap(
            mapOf(
                Side.U to Plane(Vector3d(yAxis)),
                Side.D to Plane(Vector3d(yAxis).negate()),
                Side.F to Plane(Vector3d(zAxis).negate()),
                Side.B to Plane(Vector3d(zAxis)),
                Side.L to Plane(Vector3d(xAxis).negate()),
                Side.R to Plane(Vector3d(xAxis)),
            )
        )
    }

    fun intersects(obb: OBB) = Intersectiond.testObOb(
        centerInternal,
        xAxis,
        yAxis,
        zAxis,
        halfSizeInternal,
        obb.centerInternal,
        obb.xAxis,
        obb.yAxis,
        obb.zAxis,
        obb.halfSizeInternal,
    )

    fun intersects(aabb: AABB) = Intersectiond.testObOb(
        centerInternal,
        xAxis,
        yAxis,
        zAxis,
        halfSizeInternal,
        aabb.center.toVector3d(),
        Vector3d(1.0, 0.0, 0.0),
        Vector3d(0.0, 1.0, 0.0),
        Vector3d(0.0, 0.0, 1.0),
        aabb.sizeBox.multiply(HALF).toVector3d()
    )

    fun withMax(x: Double, y: Double, z: Double) = OBB(
        minX, minY, minZ, x, y, z, quaternionInternal
    )

    fun withMin(x: Double, y: Double, z: Double) = OBB(
        x, y, z, maxX, maxY, maxZ, quaternionInternal
    )

    // if we don't have a position it's not in local space
    fun intersects(shape: VoxelShape, pos: BlockPos): Boolean {
        var result = false
        shape.forAllBoxes { x1, y1, z1, x2, y2, z2 ->
            if (intersects(AABB(x1, y1, z1, x2, y2, z2).move(pos))) {
                result = true
                return@forAllBoxes
            }
        }
        return result
    }

    fun contains(p: Vector3d): Boolean {
        // convert to local space and then just do a bounds check lol
        val l = fromWorldSpace(Vector3d(p).sub(centerInternal)).add(centerInternal)
        return l.x in minX..maxX && l.y in minY..maxY && l.z in minZ..maxZ
    }

    fun clip(aabb: AABB) = clip(OBB(aabb))

    fun clip(obb: OBB): OBBCollision? {
        // my axes
        val a = arrayOf(xAxis, yAxis, zAxis)

        // other's axes
        val b = arrayOf(obb.xAxis, obb.yAxis, obb.zAxis)

        // diff between centers
        val d = Vector3d(obb.centerInternal).sub(centerInternal)

        var bestDepth = Double.MAX_VALUE

        // collision normal, points from this toward obb
        val n = Vector3d()

        fun test(axis: Vector3d): Boolean {
            val len = axis.length()

            if (len < 1e-8) return true // near-parallel edges, axis is meaningless (as are you /j)

            val ax = Vector3d(axis).div(len)

            val ra =
                halfSizeInternal.x * Math.abs(ax.dot(a[0])) + halfSizeInternal.y * Math.abs(ax.dot(a[1])) + halfSizeInternal.z * Math.abs(
                    ax.dot(a[2])
                )

            val rb =
                obb.halfSizeInternal.x * Math.abs(ax.dot(b[0])) + obb.halfSizeInternal.y * Math.abs(ax.dot(b[1])) + obb.halfSizeInternal.z * Math.abs(
                    ax.dot(b[2])
                )

            val dist = d.dot(ax)
            val overlap = ra + rb - Math.abs(dist)

            if (overlap < 0.0) return false

            if (overlap < bestDepth) {
                bestDepth = overlap
                n.set(ax)

                // FUCK YOU DISTANCE
                if (dist < 0.0) n.negate()
            }

            return true
        }

        for (i in 0..2) if (!test(a[i])) return null
        for (i in 0..2) if (!test(b[i])) return null
        for (i in 0..2) for (j in 0..2) if (!test(a[i].cross(b[j], Vector3d()))) return null

        val deepest = obb.corners.minBy { it.value.dot(n) }
        val cornerPos = Vector3d(deepest.value)

        // my face when:
        val side = Side.entries.toTypedArray().maxBy { getSideCenter(it).sub(centerInternal).normalize().dot(n) }

        return OBBCollision(
            Vector3d(n).mul(bestDepth).add(cornerPos),
            cornerPos,
            side,
            bestDepth,
            deepest.key,
        )
    }

    // these are kinda hacky but whatever

    fun raycast(from: Vector3d, facingNormal: Vector3d): Vector3d? {
        rayPos = from.toFloat()
        rayDir = facingNormal.toFloat()

        val result = Vector2d()

        val valid = Intersectiond.intersectRayAab(
            worldToTransformedLocal(from),
            fromWorldSpace(facingNormal),
            Vector3d(halfSizeInternal).negate(),
            halfSizeInternal,
            result
        )

        if (!valid) return null

        // origin inside the box
        val t = if (result.x >= 0.0) result.x else result.y

        return Vector3d(facingNormal).mul(t).add(from)
    }

    fun raycastLineSegment(from: Vector3d, to: Vector3d): Vector3d? {
        val result = Vector2d()

        val valid = Intersectiond.intersectLineSegmentAab(
            worldToTransformedLocal(from),
            worldToTransformedLocal(to),
            Vector3d(halfSizeInternal).negate(),
            halfSizeInternal,
            result
        ) > 0

        return if (valid) Vector3d(to).sub(from).mul(result.x).add(from) else null
    }

    fun forEachCorner(consumer: (corner: Corner, pos: Vector3d) -> Unit) =
        corners.forEach { [corner, d] -> consumer(corner, Vector3d(d)) }

    fun forEachSide(consumer: (corner: Side, plane: Plane) -> Unit) = planes.forEach(consumer)

    fun forEachPosInBounds(consumer: (BlockPos) -> Unit) {
        bounds.floorBox.forEachPos(consumer)
    }

    fun getSideCenter(side: Side): Vector3d {
        val [normal, half, positive] = when (side.axis) {
            Direction.Axis.X -> Triple(xAxis, halfSizeInternal.x, side.positiveX)
            Direction.Axis.Y -> Triple(yAxis, halfSizeInternal.y, side.positiveY)
            Direction.Axis.Z -> Triple(zAxis, halfSizeInternal.z, side.positiveZ)
        }

        return Vector3d(normal).mul(if (positive) half else -half).add(centerInternal)
    }

    fun distanceSqr(pos: Vector3dc): Double {
        val local = worldToTransformedLocal(pos)
        val dx = maxOf(local.x.absoluteValue - halfSizeInternal.x, 0.0)
        val dy = maxOf(local.y.absoluteValue - halfSizeInternal.y, 0.0)
        val dz = maxOf(local.z.absoluteValue - halfSizeInternal.z, 0.0)

        return dx * dx + dy * dy + dz * dz
    }

    /**
     * Returns a pair of:
     * 1. How far along the ray is when it hit a face.
     * 2. The face normal.
     */
    fun rayEntry(from: Vector3dc, dir: Vector3dc): Pair<Double, Vector3dc>? {
        val localFrom = worldToTransformedLocal(from)
        val localDir = fromWorldSpace(dir)

        var faceMin = Double.NEGATIVE_INFINITY
        var faceMax = Double.POSITIVE_INFINITY

        var hitAxis = -1
        var hitSign = 0.0

        // we figure out what your face looks like
        // yeah, you. your face. the one reading this.
        // (help me im going insane)
        for (i in 0..2) {
            val localAxis = localFrom.get(i)
            val dirAxis = localDir.get(i)
            val halfSizeAxis = halfSizeInternal.get(i)

            if (dirAxis.absoluteValue < 1e-12) {
                if (localAxis.absoluteValue > halfSizeAxis) return null
                continue
            }

            val alongNegativeFace = (-halfSizeAxis - localAxis) / dirAxis
            val alongPositiveFace = (halfSizeAxis - localAxis) / dirAxis
            val nearFace = min(alongNegativeFace, alongPositiveFace)
            val farFace = max(alongNegativeFace, alongPositiveFace)

            if (nearFace > faceMin) {
                faceMin = nearFace
                hitAxis = i
                hitSign = if (dirAxis > 0) -1.0 else 1.0
            }

            faceMax = min(faceMax, farFace)

            // we have broken the fundamental laws of logic
            if (faceMin > faceMax) return null
        }

        if (hitAxis < 0 || faceMin <= 0) return null

        val axis = when (hitAxis) {
            0 -> xAxis
            1 -> yAxis
            2 -> zAxis
            else -> error("wtf happened here???")
        }

        return faceMin to Vector3d(axis).mul(hitSign)
    }

    operator fun get(side: Side) = planes[side]
    operator fun get(side: Corner) = Vector3d(corners[side])

    private companion object Constants {
        @JvmStatic
        val HALF = Vec3(0.5, 0.5, 0.5)
    }

    enum class Side(val positiveX: Boolean, val positiveY: Boolean, val positiveZ: Boolean, val axis: Direction.Axis) {
        U(true, true, true, Direction.Axis.Y), // up
        D(true, false, true, Direction.Axis.Y), // down
        F(true, true, false, Direction.Axis.Z), // front
        B(true, true, true, Direction.Axis.Z), // back
        L(false, true, true, Direction.Axis.X), // left
        R(true, true, true, Direction.Axis.X)  // right
    }

    enum class Corner {
        TNW, TSW, TNE, TSE, BNW, BSW, BNE, BSE
    }

    private var hitPos: Vector3f? = null
    private var rayPos: Vector3f = Vector3f(0f)
    private var rayDir: Vector3f = Vector3f(0f)

    override fun renderDebug(poseStack: PoseStack, buffer: MultiBufferSource) {
        debugObbOutline.render(poseStack, buffer)
        debugArrow.render(poseStack, buffer)

        val rayPos = Vector3f(rayPos)
        val size = 0.05
        val cam = MC.gameRenderer.mainCamera

        hitPos?.let { cast ->
            val size = 0.2

            DebugBoxOutline(
                AABB(
                    cast.x - size * 0.5,
                    cast.y - size * 0.5,
                    cast.z - size * 0.5,
                    cast.x + size * 0.5,
                    cast.y + size * 0.5,
                    cast.z + size * 0.5,
                )
            ).render(poseStack, buffer)
        }

        DebugBoxOutline(
            AABB(
                rayPos.x - size * 0.5,
                rayPos.y - size * 0.5,
                rayPos.z - size * 0.5,
                rayPos.x + size * 0.5,
                rayPos.y + size * 0.5,
                rayPos.z + size * 0.5,
            )
        ).render(poseStack, buffer)

        val ofs = Vector3f(rayPos).add(rayDir)

        DebugBoxOutline(
            AABB(
                ofs.x - size * 0.5,
                ofs.y - size * 0.5,
                ofs.z - size * 0.5,
                ofs.x + size * 0.5,
                ofs.y + size * 0.5,
                ofs.z + size * 0.5,
            ), r = 0f, b = 1f
        ).render(poseStack, buffer)

        val ofs2 = Vector3f(rayPos).add(cam.lookVector)

        DebugBoxOutline(
            AABB(
                ofs2.x - size * 0.5,
                ofs2.y - size * 0.5,
                ofs2.z - size * 0.5,
                ofs2.x + size * 0.5,
                ofs2.y + size * 0.5,
                ofs2.z + size * 0.5,
            ), r = 0f, g = 1f
        ).render(poseStack, buffer)
    }

    override fun tickDebug() {
        val cam = MC.gameRenderer.mainCamera

        hitPos = raycast(cam.position.toVector3d(), cam.lookVector.toDouble())?.toFloat()
    }

    fun withUp(up: Vector3dc) = OBB(minX, minY, minZ, maxX, maxY, maxZ, Vector3d(up))
}

data class OBBCollision(
    val intersectionCenter: Vector3d,
    val cornerPoint: Vector3d,
    val side: OBB.Side,
    val depth: Double,
    val corner: OBB.Corner?
)
