package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.world.level.levelgen.Heightmap
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.util.ARGB
import org.joml.Vector3f

object HeightMapRenderer : DebugRenderer(DebugOptions.HEIGHTMAPS) {
    private const val CHUNK_DIST = 2
    private const val BOX_HEIGHT = 0.09375f

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val level = this.minecraft.level ?: return
        val playerPos = BlockPos.containing(camX, 0.0, camZ)

        for (chunkX in -CHUNK_DIST..CHUNK_DIST) {
            for (chunkZ in -CHUNK_DIST..CHUNK_DIST) {
                val chunk = level.getChunk(playerPos.offset(chunkX * 16, 0, chunkZ * 16))

                for ((type) in chunk.getHeightmaps()) {
                    val chunkPos = chunk.pos
                    val color = this.getColor(type)

                    for (relativeX in 0..15) {
                        for (relativeZ in 0..15) {
                            val xx = SectionPos.sectionToBlockCoord(chunkPos.x, relativeX)
                            val zz = SectionPos.sectionToBlockCoord(chunkPos.z, relativeZ)
                            val height = level.getHeight(type, xx, zz) + type.ordinal * BOX_HEIGHT

                            Gizmos.cuboid(
                                AABB(
                                    (xx + 0.25f).toDouble(),
                                    height.toDouble(),
                                    (zz + 0.25f).toDouble(),
                                    (xx + 0.75f).toDouble(),
                                    (height + BOX_HEIGHT).toDouble(),
                                    (zz + 0.75f).toDouble()
                                ), GizmoStyle.fill(ARGB.colorFromFloat(1.0f, color.x(), color.y(), color.z()))
                            )
                        }
                    }
                }
            }
        }
    }

    private fun getColor(type: Heightmap.Types): Vector3f {
        return when (type) {
            Heightmap.Types.WORLD_SURFACE_WG -> Vector3f(1.0f, 1.0f, 0.0f)
            Heightmap.Types.OCEAN_FLOOR_WG -> Vector3f(1.0f, 0.0f, 1.0f)
            Heightmap.Types.WORLD_SURFACE -> Vector3f(0.0f, 0.7f, 0.0f)
            Heightmap.Types.OCEAN_FLOOR -> Vector3f(0.0f, 0.0f, 0.5f)
            Heightmap.Types.MOTION_BLOCKING -> Vector3f(0.0f, 0.3f, 0.3f)
            Heightmap.Types.MOTION_BLOCKING_NO_LEAVES -> Vector3f(0.0f, 0.5f, 0.5f)
        }
    }
}