package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.SectionPos
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.util.ARGB.color
import net.thebrokenscript.brokencore.impl.debug.util.ARGB.colorFromFloat

object ChunkBorderRenderer : DebugRenderer(DebugOptions.CHUNK_BORDERS) {
    private const val THICK_WIDTH = 4.0f
    private const val THIN_WIDTH = 1.0f
    private val CELL_BORDER = color(255, 0, 155, 155)
    private val YELLOW = color(255, 255, 255, 0)
    private val MAJOR_LINES = colorFromFloat(1.0f, 0.25f, 0.25f, 1.0f)

    override fun emitGizmos(
        camX: Double,
        camY: Double,
        camZ: Double,
        values: DebugValueAccess,
        frustum: Frustum,
        partialTicks: Float,
    ) {
        val cameraEntity = minecraft.getCameraEntity() ?: return
        val minY = minecraft.level!!.minBuildHeight
        val maxY = minecraft.level!!.maxBuildHeight + 1
        val cameraPos = SectionPos.of(cameraEntity.blockPosition())
        val startX = cameraPos.minBlockX().toDouble()
        val startZ = cameraPos.minBlockZ().toDouble()

        for (x in (-16..32).step(16)) {
            for (z in (-16..32).step(16)) {
                Gizmos.line(
                    Vec3(startX + x, minY.toDouble(), startZ + z),
                    Vec3(startX + x, maxY.toDouble(), startZ + z),
                    colorFromFloat(0.5f, 1.0f, 0.0f, 0.0f),
                    THICK_WIDTH
                )
            }
        }

        for (x in (2 until 16).step(2)) {
            val color = if (x % 4 == 0) CELL_BORDER else YELLOW

            Gizmos.line(
                Vec3(startX + x, minY.toDouble(), startZ), Vec3(startX + x, maxY.toDouble(), startZ), color, THIN_WIDTH
            )

            Gizmos.line(
                Vec3(startX + x, minY.toDouble(), startZ + 16.0),
                Vec3(startX + x, maxY.toDouble(), startZ + 16.0),
                color,
                THIN_WIDTH
            )
        }

        for (z in (2 until 16).step(2)) {
            val color = if (z % 4 == 0) CELL_BORDER else YELLOW

            Gizmos.line(
                Vec3(startX, minY.toDouble(), startZ + z), Vec3(startX, maxY.toDouble(), startZ + z), color, THIN_WIDTH
            )

            Gizmos.line(
                Vec3(startX + 16.0, minY.toDouble(), startZ + z),
                Vec3(startX + 16.0, maxY.toDouble(), startZ + z),
                color,
                THIN_WIDTH
            )
        }

        for (y in (minY..maxY).step(2)) {
            val yLine = y.toFloat()
            val color = if (y % 8 == 0) CELL_BORDER else YELLOW

            Gizmos.line(
                Vec3(startX, yLine.toDouble(), startZ), Vec3(startX, yLine.toDouble(), startZ + 16.0), color, THIN_WIDTH
            )

            Gizmos.line(
                Vec3(startX, yLine.toDouble(), startZ + 16.0),
                Vec3(startX + 16.0, yLine.toDouble(), startZ + 16.0),
                color,
                THIN_WIDTH
            )

            Gizmos.line(
                Vec3(startX + 16.0, yLine.toDouble(), startZ + 16.0),
                Vec3(startX + 16.0, yLine.toDouble(), startZ),
                color,
                THIN_WIDTH
            )

            Gizmos.line(
                Vec3(startX + 16.0, yLine.toDouble(), startZ), Vec3(startX, yLine.toDouble(), startZ), color, THIN_WIDTH
            )
        }

        for (x in (0..16).step(16)) {
            for (z in (0..16).step(16)) {
                Gizmos.line(
                    Vec3(startX + x, minY.toDouble(), startZ + z),
                    Vec3(startX + x, maxY.toDouble(), startZ + z),
                    MAJOR_LINES,
                    THICK_WIDTH
                )
            }
        }

        Gizmos.cuboid(
            AABB(
                cameraPos.minBlockX().toDouble(),
                cameraPos.minBlockY().toDouble(),
                cameraPos.minBlockZ().toDouble(),
                (cameraPos.maxBlockX() + 1).toDouble(),
                (cameraPos.maxBlockY() + 1).toDouble(),
                (cameraPos.maxBlockZ() + 1).toDouble()
            ),
            GizmoStyle.stroke(MAJOR_LINES, THIN_WIDTH),
        ).setAlwaysOnTop()

        for (y in (minY..maxY).step(16)) {
            Gizmos.line(
                Vec3(startX, y.toDouble(), startZ), Vec3(startX, y.toDouble(), startZ + 16.0), MAJOR_LINES, THICK_WIDTH
            )

            Gizmos.line(
                Vec3(startX, y.toDouble(), startZ + 16.0),
                Vec3(startX + 16.0, y.toDouble(), startZ + 16.0),
                MAJOR_LINES,
                THICK_WIDTH
            )

            Gizmos.line(
                Vec3(startX + 16.0, y.toDouble(), startZ + 16.0),
                Vec3(startX + 16.0, y.toDouble(), startZ),
                MAJOR_LINES,
                THICK_WIDTH
            )

            Gizmos.line(
                Vec3(startX + 16.0, y.toDouble(), startZ), Vec3(startX, y.toDouble(), startZ), MAJOR_LINES, THICK_WIDTH
            )
        }
    }
}