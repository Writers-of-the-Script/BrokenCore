package net.thebrokenscript.brokencore.impl.gravity

import net.minecraft.core.Direction
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.thebrokenscript.brokencore.api.collision.OBB
import net.thebrokenscript.brokencore.impl.mixinterfaces.gravity_3d.AABBExt
import org.joml.Quaterniondc
import org.joml.Vector3d
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign

object GravityCollision {
    private const val EPS = 1.0e-8
    private const val SKIN = 1.0e-5
    private const val MIN_SUPPORT_DOT = 0.5

    private val WORLD_AXES = arrayOf(
        Vec3(1.0, 0.0, 0.0),
        Vec3(0.0, 1.0, 0.0),
        Vec3(0.0, 0.0, 1.0),
    )

    class Body @JvmOverloads constructor(
        @JvmField val source: AABB,
        frame: Quaterniondc,
        anchorHeight: Double = source.ysize,
        inset: Double = 0.0,
    ) {
        internal val box: OBB

        @JvmField
        val bounds: AABB

        internal val center: Vec3
        private val centerOffset: Vec3

        @JvmField
        val up: Vec3

        @JvmField
        val feet: Vec3

        internal val verticalAxis: Direction.Axis?
        internal val projections: List<Projection>

        init {
            val axes = Array(3) { i ->
                val world = WORLD_AXES[i]
                val rotated = frame.transform(world.x, world.y, world.z, Vector3d())
                Vec3(rotated.x(), rotated.y(), rotated.z())
            }

            up = axes[1]

            val halfHeightDelta = (anchorHeight - source.ysize) * 0.5
            centerOffset = if (halfHeightDelta == 0.0) Vec3.ZERO else {
                Vec3(-up.x, 1.0 - up.y, -up.z).scale(halfHeightDelta)
            }

            val centered = if (centerOffset == Vec3.ZERO) source else source.move(centerOffset)
            val collisionBox = if (inset == 0.0) centered else centered.deflate(inset)

            center = centered.center
            box = OBB(collisionBox, frame)
            bounds = box.enclosingAabb()
            feet = center.subtract(up.scale(source.ysize * 0.5))

            verticalAxis = if (cardinalAxis(axes[0]) != null && cardinalAxis(axes[2]) != null) {
                cardinalAxis(up)
            } else {
                null
            }
            projections = if (verticalAxis == null) {
                buildList(15) {
                    for (axis in WORLD_AXES) projection(axis, axes, collisionBox)?.let { add(it) }
                    for (axis in axes) projection(axis, axes, collisionBox)?.let { add(it) }
                    for (axis in axes) {
                        for (world in WORLD_AXES) projection(axis.cross(world), axes, collisionBox)?.let { add(it) }
                    }
                }
            } else {
                emptyList()
            }
        }

        private val publishedBounds by lazy(LazyThreadSafetyMode.PUBLICATION) {
            AABB(bounds.minX, bounds.minY, bounds.minZ, bounds.maxX, bounds.maxY, bounds.maxZ).also {
                (it as AABBExt).`bc$setGravityBody`(box, centerOffset)
            }
        }

        fun collisionBounds(): AABB = publishedBounds

        private fun projection(axis: Vec3, axes: Array<Vec3>, source: AABB): Projection? {
            val length = axis.length()
            if (length <= EPS) return null
            val unit = axis.scale(1.0 / length)
            val radius = 0.5 * (
                source.xsize * abs(unit.dot(axes[0])) +
                    source.ysize * abs(unit.dot(axes[1])) +
                    source.zsize * abs(unit.dot(axes[2]))
                )
            return Projection(unit, radius)
        }

        private fun cardinalAxis(axis: Vec3): Direction.Axis? = when {
            abs(axis.x) >= 1.0 - EPS -> Direction.Axis.X
            abs(axis.y) >= 1.0 - EPS -> Direction.Axis.Y
            abs(axis.z) >= 1.0 - EPS -> Direction.Axis.Z
            else -> null
        }
    }

    @JvmStatic
    @JvmOverloads
    fun bodyFor(entity: Entity, source: AABB, frame: Quaterniondc, inset: Double = 0.0): Body {
        val anchorHeight = if (entity is Player) entity.getDimensions(Pose.STANDING).height().toDouble() else source.ysize
        return Body(source, frame, anchorHeight, inset)
    }

    internal data class Projection(val axis: Vec3, val radius: Double) {
        fun combinedRadius(halfX: Double, halfY: Double, halfZ: Double): Double =
            radius + abs(axis.x) * halfX + abs(axis.y) * halfY + abs(axis.z) * halfZ
    }

    @JvmRecord
    private data class Hit(val fraction: Double, val normal: Vec3)

    @JvmRecord
    data class Move(val movement: Vec3, val normals: List<Vec3>, val grounded: Boolean) {
        fun hitWall(up: Vec3): Boolean = normals.any { abs(it.dot(up)) < MIN_SUPPORT_DOT }

        fun hitVertical(up: Vec3): Boolean = normals.any { abs(it.dot(up)) >= MIN_SUPPORT_DOT }

        fun supportNormal(up: Vec3): Vec3? =
            normals.maxByOrNull { it.dot(up) }?.takeIf { it.dot(up) >= MIN_SUPPORT_DOT }

        fun clipVelocity(velocity: Vec3): Vec3 {
            var clipped = velocity
            for (normal in normals) clipped = slide(clipped, normal)
            return clipped
        }
    }

    @JvmStatic
    fun collide(entity: Entity, body: Body, movement: Vec3): Move {
        val direct = clip(entity, body, Vec3.ZERO, movement, blocksOnly = false)
        val vertical = movement.dot(body.up)
        val step = entity.maxUpStep().toDouble()
        val flat = movement.subtract(body.up.scale(vertical))

        if (step > EPS && vertical <= EPS && (entity.onGround() || direct.grounded) &&
            flat.lengthSqr() > EPS && direct.hitWall(body.up)
        ) {
            val lift = clip(entity, body, Vec3.ZERO, body.up.scale(step), blocksOnly = false)
            val lifted = lift.movement.dot(body.up)

            if (lifted > SKIN) {
                val traverse = clip(entity, body, lift.movement, flat, blocksOnly = false)
                val raised = lift.movement.add(traverse.movement)
                val land = clip(entity, body, raised, body.up.scale(vertical - lifted - SKIN), blocksOnly = false)
                val stepped = raised.add(land.movement)
                if (land.grounded && flat.dot(stepped.subtract(direct.movement)) > EPS) {
                    return Move(stepped, traverse.normals + land.normals, true)
                }
            }

        }

        if (vertical <= EPS && entity.onGround() && !direct.grounded) {
            val contact = clip(entity, body, direct.movement, body.up.scale(-SKIN * 4), blocksOnly = true)
            if (contact.grounded) return Move(direct.movement, direct.normals + contact.normals, true)
        }
        return direct
    }

    @JvmStatic
    fun hasSupport(entity: Entity, body: Body, offset: Vec3, depth: Double): Boolean =
        clip(entity, body, offset, body.up.scale(-depth), blocksOnly = true).grounded

    @JvmStatic
    fun canFit(entity: Entity, body: Body): Boolean {
        for (obstacle in obstacleBoxes(shapes(entity, body.bounds, blocksOnly = false), body.bounds)) {

            val intersects = if (body.verticalAxis != null) {
                body.bounds.intersects(obstacle)
            } else {
                val delta = body.center.subtract(obstacle.center)

                val halfX = obstacle.xsize * 0.5
                val halfY = obstacle.ysize * 0.5
                val halfZ = obstacle.zsize * 0.5

                body.projections.all { projection ->
                    abs(delta.dot(projection.axis)) < projection.combinedRadius(halfX, halfY, halfZ) - EPS
                }
            }

            if (intersects) return false
        }
        return true
    }

    private fun shapes(entity: Entity, query: AABB, blocksOnly: Boolean): List<VoxelShape> {
        val level = entity.level()
        val shapes = ArrayList<VoxelShape>()
        if (!blocksOnly) shapes.addAll(level.getEntityCollisions(entity, query))
        for (shape in level.getBlockCollisions(entity, query)) shapes.add(shape)
        val border = level.worldBorder
        if (border.isInsideCloseToBorder(entity, query)) shapes.add(border.collisionShape)
        return shapes
    }

    private fun obstacleBoxes(shapes: List<VoxelShape>, query: AABB): List<AABB> {
        val obstacles = ArrayList<AABB>()

        for (shape in shapes) {
            shape.forAllBoxes { x0, y0, z0, x1, y1, z1 ->
                if (x1 < query.minX || x0 > query.maxX || y1 < query.minY || y0 > query.maxY ||
                    z1 < query.minZ || z0 > query.maxZ
                ) return@forAllBoxes

                obstacles.add(
                    AABB(
                        max(x0, query.minX - 1), max(y0, query.minY - 1), max(z0, query.minZ - 1),
                        min(x1, query.maxX + 1), min(y1, query.maxY + 1), min(z1, query.maxZ + 1),
                    )
                )
            }
        }

        return obstacles
    }

    private fun clip(entity: Entity, body: Body, offset: Vec3, movement: Vec3, blocksOnly: Boolean): Move {
        if (movement.lengthSqr() <= EPS * EPS) return Move(Vec3.ZERO, emptyList(), false)

        val start = body.bounds.move(offset)
        val query = start.expandTowards(movement).inflate(SKIN)
        val shapes = shapes(entity, query, blocksOnly)

        if (shapes.isEmpty()) return Move(movement, emptyList(), false)

        val verticalAxis = body.verticalAxis
        if (verticalAxis != null) return clipCardinal(body, verticalAxis, start, movement, shapes)

        val obstacles = obstacleBoxes(shapes, query)
        var moved = Vec3.ZERO
        var remaining = movement
        val normals = ArrayList<Vec3>(3)

        for (_ in 0 until 4) {
            if (remaining.lengthSqr() <= EPS * EPS) break

            val center = body.center.add(offset).add(moved)

            var nearest: Hit? = null

            for (obstacle in obstacles) {
                val hit = sweep(body, center, remaining, obstacle) ?: continue
                if (nearest == null || hit.fraction < nearest.fraction) nearest = hit
            }

            val hit = nearest

            if (hit == null) {
                moved = moved.add(remaining)
                break
            }

            val into = -remaining.dot(hit.normal)
            val safe = max(0.0, hit.fraction - SKIN / into)

            moved = moved.add(remaining.scale(safe))

            normals.add(hit.normal)

            remaining = remaining.scale(1 - safe)

            for (contact in normals) remaining = slide(remaining, contact)
        }
        return Move(moved, normals, normals.any { it.dot(body.up) >= MIN_SUPPORT_DOT })
    }

    private fun clipCardinal(
        body: Body, vertical: Direction.Axis, start: AABB, movement: Vec3, shapes: List<VoxelShape>,
    ): Move {
        val axes = Direction.Axis.entries

        var a = axes[(vertical.ordinal + 1) % 3]

        var b = axes[(vertical.ordinal + 2) % 3]

        if (abs(movement.get(a)) < abs(movement.get(b))) {
            val first = a
            a = b
            b = first
        }

        val normals = ArrayList<Vec3>(3)
        var moved = Vec3.ZERO

        for (axis in arrayOf(vertical, a, b)) {
            val wanted = movement.get(axis)
            val actual = Shapes.collide(axis, start.move(moved), shapes, wanted)
            val unit = WORLD_AXES[axis.ordinal]
            moved = moved.add(unit.scale(actual))
            if (abs(wanted - actual) > EPS) normals.add(unit.scale(-sign(wanted)))
        }
        return Move(moved, normals, normals.any { it.dot(body.up) >= MIN_SUPPORT_DOT })
    }

    private fun sweep(body: Body, center: Vec3, movement: Vec3, box: AABB): Hit? {
        val delta = center.subtract(box.center)

        val halfX = box.xsize * 0.5
        val halfY = box.ysize * 0.5
        val halfZ = box.zsize * 0.5

        var enter = Double.NEGATIVE_INFINITY
        var exit = 1.0

        var leastOverlap = Double.POSITIVE_INFINITY

        var normal: Vec3? = null
        var overlapNormal: Vec3? = null

        for (projection in body.projections) {
            val axis = projection.axis
            val radius = projection.combinedRadius(halfX, halfY, halfZ)
            val distance = delta.dot(axis)
            val speed = movement.dot(axis)
            val overlap = radius - abs(distance)

            if (overlap < leastOverlap) {
                leastOverlap = overlap
                overlapNormal = axis.scale(if (distance < 0 || (distance == 0.0 && speed < 0)) -1.0 else 1.0)
            }

            if (abs(speed) <= EPS) {
                if (overlap <= EPS) return null
                continue
            }

            val from = (-radius - distance) / speed
            val to = (radius - distance) / speed
            val near = min(from, to)

            if (near > enter) {
                enter = near
                normal = axis.scale(-sign(speed))
            }

            exit = min(exit, max(from, to))
            if (enter >= exit || exit <= 0) return null
        }

        if (enter < -EPS) {
            val face = overlapNormal ?: return null

            return if (leastOverlap > EPS && movement.dot(face) < -EPS) Hit(0.0, face) else null
        }

        return normal?.let { Hit(max(0.0, enter), it) }
    }

    private fun slide(movement: Vec3, normal: Vec3): Vec3 {
        val dot = movement.dot(normal)
        return if (dot >= 0) movement else movement.subtract(normal.scale(dot))
    }
}
