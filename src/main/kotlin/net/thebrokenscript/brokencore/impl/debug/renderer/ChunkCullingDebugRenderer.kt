package net.thebrokenscript.brokencore.impl.debug.renderer

import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.impl.debug.DebugValueAccess
import net.thebrokenscript.brokencore.impl.debug.config.DebugOptions
import net.thebrokenscript.brokencore.impl.debug.gizmos.GizmoStyle
import net.thebrokenscript.brokencore.impl.debug.gizmos.Gizmos
import net.thebrokenscript.brokencore.impl.debug.util.ARGB
import net.thebrokenscript.brokencore.impl.debug.util.ARGB.color
import net.thebrokenscript.brokencore.impl.debug.util.ARGB.opaque
import net.thebrokenscript.brokencore.impl.debug.util.getFrustumPoints
import net.thebrokenscript.brokencore.impl.mixin.devtool.FrustumAccessor
import net.thebrokenscript.brokencore.impl.mixin.devtool.LevelRendererAccessor
import net.thebrokenscript.brokencore.impl.mixin.devtool.SectionOcclusionGraphAccessor
import net.thebrokenscript.brokencore.impl.mixin.devtool.SectionOcclusionGraphNodeAccessor
import org.joml.Vector4f

object ChunkCullingDebugRenderer : DebugRenderer(DebugOptions.CHUNK_CULLING) {
    val DIRECTIONS = Direction.entries.toTypedArray()

    override fun emitGizmos(
        camX: Double, camY: Double, camZ: Double, values: DebugValueAccess, frustum: Frustum, partialTicks: Float
    ) {
        val levelRenderer = minecraft.levelRenderer
        val sectionPath = DebugOptions.CHUNK_CULLING_SHOW_SECTION_PATHS.enabled
        val sectionVisibility = DebugOptions.CHUNK_CULLING_SHOW_SECTION_VISIBILITY.enabled

        if (sectionPath || sectionVisibility) {
            val sectionOcclusionGraph = (levelRenderer as LevelRendererAccessor).`bc$sectionOcclusionGraph`()
            val offset = (levelRenderer as LevelRendererAccessor).`bc$visibleSections`().iterator()

            while (offset.hasNext()) {
                val section = offset.next()
                val node = (sectionOcclusionGraph as SectionOcclusionGraphAccessor).`bc$getNode`(section)

                if (node != null) {
                    val renderOffset = section.origin

                    if (sectionPath) {
                        val step = (node as SectionOcclusionGraphNodeAccessor).`bc$step`()
                        val color = if (step == 0) 0 else Mth.hsvToRgb(step / 50.0f, 0.9f, 0.9f)

                        for ((i, element) in DIRECTIONS.withIndex()) {
                            if ((node as SectionOcclusionGraphNodeAccessor).`bc$hasSourceDirection`(i)) {
                                val direction = element

                                Gizmos.line(
                                    Vec3.atLowerCornerWithOffset(renderOffset, 8.0, 8.0, 8.0),
                                    Vec3.atLowerCornerWithOffset(
                                        renderOffset,
                                        (8 - 16 * direction.stepX).toDouble(),
                                        (8 - 16 * direction.stepY).toDouble(),
                                        (8 - 16 * direction.stepZ).toDouble()
                                    ),
                                    opaque(color)
                                )
                            }
                        }
                    }

                    if (sectionVisibility && !section.compiled.get().hasNoRenderableLayers()) {
                        var hiddenFaces = 0

                        for (face1 in DIRECTIONS) {
                            for (face2 in DIRECTIONS) {
                                val canSeeEachOther = section.compiled.get().facesCanSeeEachother(face1, face2)

                                if (!canSeeEachOther) {
                                    hiddenFaces++
                                    Gizmos.line(
                                        Vec3.atLowerCornerWithOffset(
                                            renderOffset,
                                            (8 + 8 * face1.stepX).toDouble(),
                                            (8 + 8 * face1.stepY).toDouble(),
                                            (8 + 8 * face1.stepZ).toDouble()
                                        ),
                                        Vec3.atLowerCornerWithOffset(
                                            renderOffset,
                                            (8 + 8 * face2.stepX).toDouble(),
                                            (8 + 8 * face2.stepY).toDouble(),
                                            (8 + 8 * face2.stepZ).toDouble()
                                        ),
                                        color(255, 255, 0, 0),
                                    )
                                }
                            }
                        }

                        if (hiddenFaces > 0) {
                            val delta = 0.5
                            val alpha = 0.2f

                            Gizmos.cuboid(
                                section.boundingBox.deflate(delta),
                                GizmoStyle.fill(ARGB.colorFromFloat(alpha, 0.9F, 0.9F, 0.0F))
                            )
                        }
                    }
                }
            }
        }

        val capturedFrustum = (levelRenderer as LevelRendererAccessor).`bc$capturedFrustum`()

        if (capturedFrustum != null) {
            val capFrustum = capturedFrustum as FrustumAccessor
            val offset = Vec3(capFrustum.`bc$camX`(), capFrustum.`bc$camY`(), capFrustum.`bc$camZ`())
            val frustumPoints = capturedFrustum.getFrustumPoints()

            addFrustumQuad(offset, frustumPoints, 0, 1, 2, 3, 0, 1, 1)
            addFrustumQuad(offset, frustumPoints, 4, 5, 6, 7, 1, 0, 0)
            addFrustumQuad(offset, frustumPoints, 0, 1, 5, 4, 1, 1, 0)
            addFrustumQuad(offset, frustumPoints, 2, 3, 7, 6, 0, 0, 1)
            addFrustumQuad(offset, frustumPoints, 0, 4, 7, 3, 0, 1, 0)
            addFrustumQuad(offset, frustumPoints, 1, 5, 6, 2, 1, 0, 1)
            addFrustumLine(offset, frustumPoints[0], frustumPoints[1])
            addFrustumLine(offset, frustumPoints[1], frustumPoints[2])
            addFrustumLine(offset, frustumPoints[2], frustumPoints[3])
            addFrustumLine(offset, frustumPoints[3], frustumPoints[0])
            addFrustumLine(offset, frustumPoints[4], frustumPoints[5])
            addFrustumLine(offset, frustumPoints[5], frustumPoints[6])
            addFrustumLine(offset, frustumPoints[6], frustumPoints[7])
            addFrustumLine(offset, frustumPoints[7], frustumPoints[4])
            addFrustumLine(offset, frustumPoints[0], frustumPoints[4])
            addFrustumLine(offset, frustumPoints[1], frustumPoints[5])
            addFrustumLine(offset, frustumPoints[2], frustumPoints[6])
            addFrustumLine(offset, frustumPoints[3], frustumPoints[7])
        }
    }

    private fun addFrustumLine(offset: Vec3, a: Vector4f, b: Vector4f) {
        Gizmos.line(
            Vec3(offset.x + a.x, offset.y + a.y, offset.z + a.z),
            Vec3(offset.x + b.x, offset.y + b.y, offset.z + b.z),
            -16777216
        )
    }

    private fun addFrustumQuad(
        offset: Vec3,
        frustumPoints: Array<Vector4f>,
        i0: Int,
        i1: Int,
        i2: Int,
        i3: Int,
        r: Int,
        g: Int,
        b: Int,
    ) {
        val alpha = 0.25f

        Gizmos.rect(
            Vec3(
                frustumPoints[i0].x().toDouble(),
                frustumPoints[i0].y().toDouble(),
                frustumPoints[i0].z().toDouble(),
            ).add(offset),

            Vec3(
                frustumPoints[i1].x().toDouble(),
                frustumPoints[i1].y().toDouble(),
                frustumPoints[i1].z().toDouble(),
            ).add(offset),

            Vec3(
                frustumPoints[i2].x().toDouble(),
                frustumPoints[i2].y().toDouble(),
                frustumPoints[i2].z().toDouble(),
            ).add(offset),

            Vec3(
                frustumPoints[i3].x().toDouble(),
                frustumPoints[i3].y().toDouble(),
                frustumPoints[i3].z().toDouble(),
            ).add(offset),

            GizmoStyle.fill(ARGB.colorFromFloat(alpha, r.toFloat(), g.toFloat(), b.toFloat())),
        )
    }
}