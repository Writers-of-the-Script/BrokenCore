package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.level.pathfinder.Path
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.gizmos.TextGizmo.Style
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions
import net.thebrokenscript.brokencore.impl.debug.util.ARGB
import java.lang.String
import java.util.*
import kotlin.Any
import kotlin.Boolean
import kotlin.Double
import kotlin.Float
import kotlin.arrayOf
import kotlin.math.abs

object PathfindingRenderer : DebugRenderer(DebugOptions.PATHFINDING) {
    private const val MAX_RENDER_DIST = 80.0f
    private const val MAX_TARGETING_DIST = 8
    private const val SHOW_ONLY_SELECTED = false
    private const val SHOW_OPEN_CLOSED = true
    private const val SHOW_OPEN_CLOSED_COST_MALUS = false
    private const val SHOW_OPEN_CLOSED_NODE_TYPE_WITH_TEXT = false
    private const val SHOW_OPEN_CLOSED_NODE_TYPE_WITH_BOX = true
    private const val SHOW_GROUND_LABELS = true
    private const val TEXT_SCALE = 0.32f

    private fun renderPath(camX: Double, camY: Double, camZ: Double, path: Path, maxNodeDistance: Float) {
        renderPath(path, maxNodeDistance, SHOW_OPEN_CLOSED, SHOW_GROUND_LABELS, camX, camY, camZ)
    }

    fun renderPath(
        path: Path,
        maxNodeDistance: Float,
        renderOpenAndClosedSets: Boolean,
        renderGroundLabels: Boolean,
        camX: Double,
        camY: Double,
        camZ: Double
    ) {
        renderPathLine(path, camX, camY, camZ)

        val pos = path.target

        if (distanceToCamera(pos, camX, camY, camZ) <= MAX_RENDER_DIST) {
            Gizmos.cuboid(
                AABB(
                    (pos.x + 0.25f).toDouble(),
                    (pos.y + 0.25f).toDouble(),
                    pos.z + 0.25,
                    (pos.x + 0.75f).toDouble(),
                    (pos.y + 0.75f).toDouble(),
                    (pos.z + 0.75f).toDouble()
                ), GizmoStyle.fill(ARGB.colorFromFloat(0.5f, 0.0f, 1.0f, 0.0f))
            )

            for (i in 0..<path.nodeCount) {
                val n = path.getNode(i)

                if (distanceToCamera(n.asBlockPos(), camX, camY, camZ) <= MAX_RENDER_DIST) {
                    val r = if (i == path.nextNodeIndex) 1.0f else 0.0f
                    val b = if (i == path.nextNodeIndex) 0.0f else 1.0f

                    val aabb = AABB(
                        (n.x + 0.5f - maxNodeDistance).toDouble(),
                        (n.y + 0.01f * i).toDouble(),
                        (n.z + 0.5f - maxNodeDistance).toDouble(),
                        (n.x + 0.5f + maxNodeDistance).toDouble(),
                        (n.y + 0.25f + 0.01f * i).toDouble(),
                        (n.z + 0.5f + maxNodeDistance).toDouble()
                    )

                    Gizmos.cuboid(aabb, GizmoStyle.fill(ARGB.colorFromFloat(0.5f, r, 0.0f, b)))
                }
            }
        }

        val debugData = path.debugData()

        if (renderOpenAndClosedSets && debugData != null) {
            for (node in debugData.closedSet()) {
                if (distanceToCamera(node.asBlockPos(), camX, camY, camZ) <= MAX_RENDER_DIST) {
                    Gizmos.cuboid(
                        AABB(
                            (node.x + 0.5f - maxNodeDistance / 2.0f).toDouble(),
                            (node.y + 0.01f).toDouble(),
                            (node.z + 0.5f - maxNodeDistance / 2.0f).toDouble(),
                            (node.x + 0.5f + maxNodeDistance / 2.0f).toDouble(),
                            node.y + 0.1,
                            (node.z + 0.5f + maxNodeDistance / 2.0f).toDouble()
                        ), GizmoStyle.fill(ARGB.colorFromFloat(0.5f, 1.0f, 0.8f, 0.8f))
                    )
                }
            }

            for (node in debugData.openSet()) {
                if (distanceToCamera(node.asBlockPos(), camX, camY, camZ) <= MAX_RENDER_DIST) {
                    Gizmos.cuboid(
                        AABB(
                            (node.x + 0.5f - maxNodeDistance / 2.0f).toDouble(),
                            (node.y + 0.01f).toDouble(),
                            (node.z + 0.5f - maxNodeDistance / 2.0f).toDouble(),
                            (node.x + 0.5f + maxNodeDistance / 2.0f).toDouble(),
                            node.y + 0.1,
                            (node.z + 0.5f + maxNodeDistance / 2.0f).toDouble()
                        ), GizmoStyle.fill(ARGB.colorFromFloat(0.5f, 0.8f, 1.0f, 1.0f))
                    )
                }
            }
        }

        if (renderGroundLabels) {
            for (i in 0..<path.nodeCount) {
                val n = path.getNode(i)

                if (distanceToCamera(n.asBlockPos(), camX, camY, camZ) <= MAX_RENDER_DIST) {
                    Gizmos.billboardText(
                        String.valueOf(n.type),
                        Vec3(n.x + 0.5, n.y + 0.75, n.z + 0.5),
                        Style.whiteAndCentered().withScale(TEXT_SCALE)
                    ).setAlwaysOnTop()

                    Gizmos.billboardText(
                        kotlin.String.format(Locale.ROOT, "%.2f", *arrayOf<Any?>(n.costMalus)),
                        Vec3(n.x + 0.5, n.y + 0.25, n.z + 0.5),
                        Style.whiteAndCentered().withScale(TEXT_SCALE)
                    ).setAlwaysOnTop()
                }
            }
        }
    }

    fun renderPathLine(path: Path, camX: Double, camY: Double, camZ: Double) {
        if (path.nodeCount >= 2) {
            var last: Vec3 = path.getNode(0).asVec3()

            for (i in 1..<path.nodeCount) {
                val n = path.getNode(i)

                if (distanceToCamera(n.asBlockPos(), camX, camY, camZ) > MAX_RENDER_DIST) {
                    last = n.asVec3()
                } else {
                    val hue = i.toFloat() / path.nodeCount * 0.33f
                    val color = ARGB.opaque(Mth.hsvToRgb(hue, 0.9f, 0.9f))

                    Gizmos.arrow(last.add(0.5, 0.5, 0.5), n.asVec3().add(0.5, 0.5, 0.5), color)
                    last = n.asVec3()
                }
            }
        }
    }

    private fun distanceToCamera(n: BlockPos, camX: Double, camY: Double, camZ: Double) =
        (abs(n.x - camX) + abs(n.y - camY) + abs(n.z - camZ)).toFloat()

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        values.forEachEntity(DebugSubscriptions.ENTITY_PATHS) { _, info ->
            renderPath(
                camX, camY, camZ, info.path, info.maxNodeDistance
            )
        }
    }
}