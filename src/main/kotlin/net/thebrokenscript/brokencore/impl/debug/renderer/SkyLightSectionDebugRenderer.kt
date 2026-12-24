package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.Direction
import net.minecraft.core.SectionPos
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.lighting.LayerLightSectionStorage.SectionType
import net.minecraft.world.level.lighting.LevelLightEngine
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape
import net.minecraft.world.phys.shapes.DiscreteVoxelShape
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.util.ARGB
import java.time.Duration
import java.time.Instant

object SkyLightSectionDebugRenderer : DebugRenderer(DebugOptions.SKY_LIGHT_SECTIONS) {
    private var lastUpdateTime = Instant.now()
    private var data: SectionData? = null

    private val REFRESH_INTERVAL = Duration.ofMillis(500L)
    private const val RADIUS = 10

    private val LIGHT_AND_BLOCKS_COLOR: Int = ARGB.colorFromFloat(0.25f, 1.0f, 1.0f, 0.0f)
    private val LIGHT_ONLY_COLOR: Int = ARGB.colorFromFloat(0.125f, 0.25f, 0.125f, 0.0f)

    private fun renderFaces(shape: DiscreteVoxelShape, minSection: SectionPos, color: Int) {
        shape.forAllFaces { direction, x, y, z ->
            val sectionX = x + minSection.x
            val sectionY = y + minSection.y
            val sectionZ = z + minSection.z

            renderFace(direction, sectionX, sectionY, sectionZ, color)
        }
    }

    private fun renderEdges(shape: DiscreteVoxelShape, minSection: SectionPos, color: Int) {
        shape.forAllEdges({ x0, y0, z0, x1, y1, z1 ->
            val sectionX0 = x0 + minSection.x
            val sectionY0 = y0 + minSection.y
            val sectionZ0 = z0 + minSection.z
            val sectionX1 = x1 + minSection.x
            val sectionY1 = y1 + minSection.y
            val sectionZ1 = z1 + minSection.z

            renderEdge(sectionX0, sectionY0, sectionZ0, sectionX1, sectionY1, sectionZ1, color)
        }, true)
    }

    private fun renderFace(direction: Direction, sectionX: Int, sectionY: Int, sectionZ: Int, color: Int) {
        val cuboidCornerA = Vec3(
            SectionPos.sectionToBlockCoord(sectionX).toDouble(),
            SectionPos.sectionToBlockCoord(sectionY).toDouble(),
            SectionPos.sectionToBlockCoord(sectionZ).toDouble()
        )

        val cuboidCornerB = cuboidCornerA.add(16.0, 16.0, 16.0)

        Gizmos.rect(cuboidCornerA, cuboidCornerB, direction, GizmoStyle.fill(color))
    }

    private fun renderEdge(
        sectionX0: Int, sectionY0: Int, sectionZ0: Int, sectionX1: Int, sectionY1: Int, sectionZ1: Int, color: Int
    ) {
        val x0 = SectionPos.sectionToBlockCoord(sectionX0).toDouble()
        val y0 = SectionPos.sectionToBlockCoord(sectionY0).toDouble()
        val z0 = SectionPos.sectionToBlockCoord(sectionZ0).toDouble()
        val x1 = SectionPos.sectionToBlockCoord(sectionX1).toDouble()
        val y1 = SectionPos.sectionToBlockCoord(sectionY1).toDouble()
        val z1 = SectionPos.sectionToBlockCoord(sectionZ1).toDouble()
        val opaqueColor = ARGB.opaque(color)

        Gizmos.line(Vec3(x0, y0, z0), Vec3(x1, y1, z1), opaqueColor)
    }

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val time = Instant.now()

        if (data == null || Duration.between(lastUpdateTime, time) > REFRESH_INTERVAL) {
            lastUpdateTime = time

            data = SectionData(
                minecraft.level!!.lightEngine, SectionPos.of(minecraft.player!!.blockPosition()), RADIUS, LightLayer.SKY
            )
        }

        val data = data ?: return

        renderEdges(data.lightAndBlocksShape, data.minPos, LIGHT_AND_BLOCKS_COLOR)
        renderEdges(data.lightShape, data.minPos, LIGHT_ONLY_COLOR)
        renderFaces(data.lightAndBlocksShape, data.minPos, LIGHT_AND_BLOCKS_COLOR)
        renderFaces(data.lightShape, data.minPos, LIGHT_ONLY_COLOR)
    }

    private class SectionData(engine: LevelLightEngine, centerPos: SectionPos, radius: Int, lightLayer: LightLayer) {
        val lightAndBlocksShape: DiscreteVoxelShape
        val lightShape: DiscreteVoxelShape
        val minPos: SectionPos

        init {
            val size = radius * 2 + 1

            lightAndBlocksShape = BitSetDiscreteVoxelShape(size, size, size)
            lightShape = BitSetDiscreteVoxelShape(size, size, size)

            for (z in 0..<size) {
                for (y in 0..<size) {
                    for (x in 0..<size) {
                        val pos = SectionPos.of(
                            centerPos.x() + x - radius, centerPos.y() + y - radius, centerPos.z() + z - radius
                        )

                        val type = engine.getDebugSectionType(lightLayer, pos)

                        if (type == SectionType.LIGHT_AND_DATA) {
                            lightAndBlocksShape.fill(x, y, z)
                            lightShape.fill(x, y, z)
                        } else if (type == SectionType.LIGHT_ONLY) {
                            lightShape.fill(x, y, z)
                        }
                    }
                }
            }

            minPos = SectionPos.of(centerPos.x() - radius, centerPos.y() - radius, centerPos.z() - radius)
        }
    }
}