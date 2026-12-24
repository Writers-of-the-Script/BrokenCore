package net.thebrokenscript.brokencore.impl.debug.gizmos.rendering

import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.*
import net.minecraft.client.Camera
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.util.Mth
import net.thebrokenscript.brokencore.api.dsl.MC
import net.thebrokenscript.brokencore.impl.debug.gizmos.rendering.DrawableGizmoPrimitives.TriangleFan
import org.joml.Matrix4fc
import org.joml.Vector3f
import org.joml.Vector4f
import kotlin.math.abs

object GizmoFeatureRenderer {
    @JvmStatic
    fun renderGroup(
        poseStack: PoseStack, bufs: MultiBufferSource, cam: Camera, group: DrawableGizmoPrimitives.Group
    ) {
        val camera = CameraRenderState.create(cam, Tesselator.getInstance())

        this.buildQuads(poseStack, bufs, group.quads, camera)
        this.buildTriangleFans(poseStack, group.triangleFans, camera)
        this.buildLines(poseStack, bufs, group.lines, camera, RenderSystem.getModelViewMatrix())
        this.buildTexts(poseStack, bufs, group.texts, camera, MC.font)
        this.buildPoints(poseStack, bufs, group.points, camera)
    }

    private fun buildTexts(
        poseStack: PoseStack,
        bufs: MultiBufferSource,
        texts: MutableList<DrawableGizmoPrimitives.Text>,
        camera: CameraRenderState,
        font: Font
    ) {
        if (texts.isNotEmpty() && camera.initialized) {
            val camX: Double = camera.pos.x()
            val camY: Double = camera.pos.y()
            val camZ: Double = camera.pos.z()

            for ((pos, text, style) in texts) {
                poseStack.pushPose()

                poseStack.translate(
                    (pos.x() - camX).toFloat(), (pos.y() - camY).toFloat(), (pos.z() - camZ).toFloat()
                )

                poseStack.mulPose(camera.orientation)
                poseStack.scale(style.scale / 16.0f, -style.scale / 16.0f, style.scale / 16.0f)

                val fontX = if (style.adjustLeft.isEmpty) {
                    -font.width(text) / 2.0f
                } else {
                    (-style.adjustLeft.asDouble).toFloat() / style.scale
                }

                val pose = poseStack.last().pose()

                font.drawInBatch(
                    text, fontX, 0f, style.color, false, pose, bufs, Font.DisplayMode.NORMAL, 0, 0xF000F0
                )

                poseStack.popPose()
            }
        }
    }

    private fun buildLines(
        poseStack: PoseStack,
        bufs: MultiBufferSource,
        lines: MutableList<DrawableGizmoPrimitives.Line>,
        camera: CameraRenderState,
        modelViewMatrix: Matrix4fc
    ) {
        if (lines.isNotEmpty()) {
            val pose = poseStack.last()
            val start = Vector4f()
            val end = Vector4f()
            val startViewSpace = Vector4f()
            val endViewSpace = Vector4f()
            val intersectionInWorld = Vector4f()
            val camX: Double = camera.pos.x()
            val camY: Double = camera.pos.y()
            val camZ: Double = camera.pos.z()

            for ((start1, end1, color, width) in lines) {
                start.set(start1.x() - camX, start1.y() - camY, start1.z() - camZ, 1.0)
                end.set(end1.x() - camX, end1.y() - camY, end1.z() - camZ, 1.0)
                start.mul(modelViewMatrix, startViewSpace)
                end.mul(modelViewMatrix, endViewSpace)

                val startIsBehindCamera = startViewSpace.z > -0.05f
                val endIsBehindCamera = endViewSpace.z > -0.05f

                if (!startIsBehindCamera || !endIsBehindCamera) {
                    if (startIsBehindCamera || endIsBehindCamera) {
                        val denom = endViewSpace.z - startViewSpace.z

                        if (abs(denom) < 1.0E-9f) {
                            continue
                        }

                        val intersection = Mth.clamp((-0.05f - startViewSpace.z) / denom, 0.0f, 1.0f)

                        start.lerp(end, intersection, intersectionInWorld)

                        if (startIsBehindCamera) {
                            start.set(intersectionInWorld)
                        } else {
                            end.set(intersectionInWorld)
                        }
                    }

                    // FIXME: width isn't respected here for performance

//                    val ty = RenderType.debugLineStrip(width.toDouble())
                    val ty = RenderType.lines()
                    val builder = bufs.getBuffer(ty)

                    builder
                        .addVertex(pose, start.x, start.y, start.z)
                        .setNormal(pose, end.x - start.x, end.y - start.y, end.z - start.z)
                        .setColor(color)

                    builder
                        .addVertex(pose, end.x, end.y, end.z)
                        .setNormal(pose, end.x - start.x, end.y - start.y, end.z - start.z)
                        .setColor(color)

//                    if (bufs is MultiBufferSource.BufferSource) bufs.endBatch(ty)
                }
            }
        }
    }

    private fun buildTriangleFans(
        poseStack: PoseStack, triangleFans: MutableList<TriangleFan>, camera: CameraRenderState
    ) {
        if (triangleFans.isNotEmpty()) {
            val pose = poseStack.last()
            val camX = camera.pos.x()
            val camY = camera.pos.y()
            val camZ = camera.pos.z()

            for ((points, color) in triangleFans) {
                val builder =
                    camera.tesselator.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR)

                for (point in points) {
                    builder.addVertex(
                        pose, (point.x() - camX).toFloat(), (point.y() - camY).toFloat(), (point.z() - camZ).toFloat()
                    ).setColor(color)
                }

                RenderSystem.setShader(GameRenderer::getPositionColorShader)
                RenderSystem.enableBlend()
                BufferUploader.drawWithShader(builder.buildOrThrow())
            }
        }
    }

    private fun buildQuads(
        poseStack: PoseStack,
        bufs: MultiBufferSource,
        quads: MutableList<DrawableGizmoPrimitives.Quad>,
        camera: CameraRenderState
    ) {
        if (quads.isNotEmpty()) {
            val builder = bufs.getBuffer(RenderType.debugQuads())
            val pose = poseStack.last()
            val camX = camera.pos.x()
            val camY = camera.pos.y()
            val camZ = camera.pos.z()

            for ((a, b, c, d, color) in quads) {
                builder.addVertex(
                    pose, (a.x() - camX).toFloat(), (a.y() - camY).toFloat(), (a.z() - camZ).toFloat()
                ).setColor(color)

                builder.addVertex(
                    pose, (b.x() - camX).toFloat(), (b.y() - camY).toFloat(), (b.z() - camZ).toFloat()
                ).setColor(color)

                builder.addVertex(
                    pose, (c.x() - camX).toFloat(), (c.y() - camY).toFloat(), (c.z() - camZ).toFloat()
                ).setColor(color)

                builder.addVertex(
                    pose, (d.x() - camX).toFloat(), (d.y() - camY).toFloat(), (d.z() - camZ).toFloat()
                ).setColor(color)
            }
        }
    }

    private fun buildPoints(
        poseStack: PoseStack,
        bufs: MultiBufferSource,
        points: MutableList<DrawableGizmoPrimitives.Point>,
        camera: CameraRenderState
    ) {
        if (points.isNotEmpty()) {
            val pose = poseStack.last()
            val camX = camera.pos.x()
            val camY = camera.pos.y()
            val camZ = camera.pos.z()

            for ((pos, color, size) in points) {
                val builder: VertexConsumer = bufs.getBuffer(RenderType.debugLineStrip(size.toDouble()))

                builder
                    .addVertex(pose, (pos.x() - camX).toFloat(), (pos.y() - camY).toFloat(), (pos.z() - camZ).toFloat())
                    .setColor(color)
            }
        }
    }
}