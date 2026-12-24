@file:JvmName("RenderingUtil")

package net.thebrokenscript.brokencore.api.dsl

import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.*
import com.mojang.math.Axis
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.*
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FastColor
import net.minecraft.world.phys.Vec3
import net.thebrokenscript.brokencore.api.client.util.Billboarder
import net.thebrokenscript.brokencore.api.client.util.ClientMixinBridge.worldModelMatrix
import net.thebrokenscript.brokencore.api.client.util.ClientMixinBridge.worldProjectionMatrix
import net.thebrokenscript.brokencore.api.render.LiveDepthTexture
import net.thebrokenscript.brokencore.impl.mixin.client.features.post.PostChainPassesAccessor
import net.thebrokenscript.brokencore.impl.mixin.client.features.post.PostPassAccessor
import org.joml.*
import kotlin.math.atan2

val Minecraft.projectionMatrix: Matrix4f get() = Matrix4f(RenderSystem.getProjectionMatrix())

fun Minecraft.newEntityRenderContext() = EntityRendererProvider.Context(
    MC.entityRenderDispatcher,
    MC.itemRenderer,
    MC.blockRenderer,
    ItemInHandRenderer(MC, MC.entityRenderDispatcher, MC.itemRenderer),
    MC.resourceManager,
    MC.entityModels,
    MC.font
)

fun <T> PoseStack.pushPop(block: () -> T): T = pushPose().run { block() }.also { popPose() }
fun PoseStack.translate(vec: Vec3) = translate(vec.x, vec.y, vec.z)
fun PoseStack.translate(vec: Vector3fc) = translate(vec.x(), vec.y(), vec.z())
fun PoseStack.translate(vec: Vector3dc) = translate(vec.x(), vec.y(), vec.z())

fun PoseStack.scale(scalar: Number) = scale(scalar.toFloat(), scalar.toFloat(), scalar.toFloat())
fun PoseStack.billboard() = Billboarder.withCameraRotation(this)

fun GuiGraphics.blitFullScreen(sprite: ResourceLocation, uMin: Float, vMin: Float, uMax: Float, vMax: Float, zOffset: Float = 0f) {
    val window = MC.window.guiScaledWidth
    blitSprite(sprite, 0f, 0f, guiWidth().toFloat(), guiHeight().toFloat(), uMin, vMin, uMax, vMax, zOffset)
}

fun GuiGraphics.blit(
    atlasLocation: ResourceLocation, x: Int, y: Int, uOffset: Float, vOffset: Float, width: Int, height: Int, textureWidth: Int, textureHeight: Int, blitOffset: Int, color: Int
) {
    val minU = uOffset / textureWidth.toFloat()
    val minV = vOffset / textureHeight.toFloat()
    val maxU = (uOffset + width) / textureWidth.toFloat()
    val maxV = (vOffset + height) / textureHeight.toFloat()
    val x2 = x + width
    val y2 = y + height
    RenderSystem.enableBlend()
    RenderSystem.setShaderTexture(0, atlasLocation)
    RenderSystem.setShader { GameRenderer.getPositionTexColorShader() }
    val matrix4f = pose().last().pose()
    val buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR)
    buf.addVertex(matrix4f, x.toFloat(), y.toFloat(), blitOffset.toFloat()).setUv(minU, minV).setColor(color)
    buf.addVertex(matrix4f, x.toFloat(), y2.toFloat(), blitOffset.toFloat()).setUv(minU, maxV).setColor(color)
    buf.addVertex(matrix4f, x2.toFloat(), y2.toFloat(), blitOffset.toFloat()).setUv(maxU, maxV).setColor(color)
    buf.addVertex(matrix4f, x2.toFloat(), y.toFloat(), blitOffset.toFloat()).setUv(maxU, minV).setColor(color)
    BufferUploader.drawWithShader(buf.buildOrThrow())
    RenderSystem.disableBlend()

}

fun GuiGraphics.line(startX: Float, startY: Float, endX: Float, endY: Float, zIndex: Int, thickness: Float, r: Float, g: Float, b: Float, a: Float) {
    val vec = Vector2f(startX, startY)
    val l = vec.distance(endX, endY)
    val mat = Matrix4f(pose().last().pose())
    val color = FastColor.ARGB32.colorFromFloat(a, r, g, b)
    val buf = bufferSource().getBuffer(RenderType.gui())
    mat.translate(startX, startY, 0f)
    mat.rotate(Axis.ZP.rotation(atan2(endY - startY, endX - startX)))
    val minY = thickness * -0.25f
    val maxY = thickness * 0.25f
    buf.addVertex(mat, 0f, minY, zIndex.toFloat()).setColor(color)
    buf.addVertex(mat, 0f, maxY, zIndex.toFloat()).setColor(color)
    buf.addVertex(mat, l, maxY, zIndex.toFloat()).setColor(color)
    buf.addVertex(mat, l, minY, zIndex.toFloat()).setColor(color)
    bufferSource().endBatch(RenderType.gui())
}

fun GuiGraphics.directionalTriangle(startX: Float, startY: Float, endX: Float, endY: Float, zIndex: Int, thickness: Float, r: Float, g: Float, b: Float, a: Float) {
    val vec = Vector2f(startX, startY)
    val l = vec.distance(endX, endY)
    val mat = Matrix4f(pose().last().pose())
    val color = FastColor.ARGB32.colorFromFloat(a, r, g, b)
    val buf = bufferSource().getBuffer(RenderType.gui())
    mat.translate(startX, startY, 0f)
    mat.rotate(Axis.ZP.rotation(atan2(endY - startY, endX - startX)))
    val minY = thickness * -0.25f
    val maxY = thickness * 0.25f
    buf.addVertex(mat, 0f, minY, zIndex.toFloat()).setColor(color)
    buf.addVertex(mat, 0f, maxY, zIndex.toFloat()).setColor(color)
    buf.addVertex(mat, l, maxY / 8f, zIndex.toFloat()).setColor(color)
    buf.addVertex(mat, l, minY / 8f, zIndex.toFloat()).setColor(color)
    bufferSource().endBatch(RenderType.gui())
}

fun GuiGraphics.inWorldLine(startX: Float, startY: Float, startZ: Float, endX: Float, endY: Float, endZ: Float, thickness: Float, r: Float, g: Float, b: Float, a: Float) {
    val mat = MC.worldModelMatrix.mul(MC.worldProjectionMatrix)
    val color = FastColor.ARGB32.colorFromFloat(a, r, g, b)
    val buf = bufferSource().getBuffer(RenderType.lines())
    val start = Vector3f(startX, startY, startZ)
    val end = Vector3f(endX, endY, endZ)
    val normalStart = Vector3f(end).sub(start).normalize()
    val normalEnd = Vector3f(start).sub(end).normalize()
    val oldWidth = RenderSystem.getShaderLineWidth()
    RenderSystem.lineWidth(thickness)
    buf.addVertex(mat, startX, startY, startZ).setColor(color).setNormal(normalStart.x, normalStart.y, normalStart.z)
    buf.addVertex(mat, endX, endY, endZ).setColor(color).setNormal(normalEnd.x, normalEnd.y, normalEnd.z)
    bufferSource().endBatch()
    RenderSystem.lineWidth(oldWidth)
}

fun GuiGraphics.fill(minX: Float, minY: Float, maxX: Float, maxY: Float, zIndex: Int, color: Int) {
    val mat = Matrix4f(pose().last().pose())
    val buf = bufferSource().getBuffer(RenderType.gui())
    buf.addVertex(mat, minX, minY, zIndex.toFloat()).setColor(color)
    buf.addVertex(mat, minX, maxY, zIndex.toFloat()).setColor(color)
    buf.addVertex(mat, maxX, maxY, zIndex.toFloat()).setColor(color)
    buf.addVertex(mat, maxX, minY, zIndex.toFloat()).setColor(color)
    flush()
}


fun GuiGraphics.blitSprite(sprite: ResourceLocation, x: Float, y: Float, width: Float, height: Float, uMin: Float, vMin: Float, uMax: Float, vMax: Float, zOffset: Float = 0f) {
    val x2 = x + width
    val y2 = y + height
    val spr = MC.guiSprites.getSprite(sprite)
    val uMin = spr.getU(uMin)
    val uMax = spr.getU(uMax)
    val vMin = spr.getV(vMin)
    val vMax = spr.getV(vMax)
    RenderSystem.setShaderTexture(0, spr.atlasLocation())
    RenderSystem.setShader { GameRenderer.getPositionTexShader() }
    val matrix4f: Matrix4f = pose().last().pose()
    val buff = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX)
    buff.addVertex(matrix4f, x, y, zOffset).setUv(uMin, vMin)
    buff.addVertex(matrix4f, x, y2, zOffset).setUv(uMin, vMax)
    buff.addVertex(matrix4f, x2, y2, zOffset).setUv(uMax, vMax)
    buff.addVertex(matrix4f, x2, y, zOffset).setUv(uMax, vMin)
    BufferUploader.drawWithShader(buff.buildOrThrow())
}

val PostChain.passes: List<PostPass>
    get() = (this as PostChainPassesAccessor).`brokencore$getPasses`()

fun PostChain.setUniform(name: String, value: Int) {
    passes.forEach { it.effect.safeGetUniform(name).set(value) }
}

fun PostChain.setUniform(name: String, value: Vector2i) {
    passes.forEach { it.effect.safeGetUniform(name).set(value.x, value.y) }
}

fun PostChain.setUniform(name: String, value: Vector3i) {
    passes.forEach { it.effect.safeGetUniform(name).set(value.x, value.y, value.z) }
}

fun PostChain.setUniform(name: String, value: Vector4i) {
    passes.forEach { it.effect.safeGetUniform(name).set(value.x, value.y, value.z, value.w) }
}

fun PostChain.setUniformF(name: String, value: Float) {
    passes.forEach { it.effect.safeGetUniform(name).set(value) }
}

fun PostChain.setUniform(name: String, value: Vector2f) {
    passes.forEach { it.effect.safeGetUniform(name).set(value.x, value.y) }
}

fun PostChain.setUniform(name: String, value: Vector3f) {
    passes.forEach { it.effect.safeGetUniform(name).set(value.x, value.y, value.z) }
}

fun PostChain.setUniform(name: String, value: Vector4f) {
    passes.forEach { it.effect.safeGetUniform(name).set(value.x, value.y, value.z, value.w) }
}

fun PostChain.setUniform(name: String, value: Matrix4f) {
    passes.forEach { it.effect.safeGetUniform(name).set(value) }
}

fun PostChain.setUniform(name: String, value: FloatArray) {
    passes.forEach { it.effect.safeGetUniform(name).set(value) }
}

fun PostChain.setSampler(name: String, value: RenderTarget, depth: Boolean) {
    passes.forEach { it.effect.setSampler(name) { if (depth) value.depthTextureId else value.colorTextureId } }
}

fun ShaderInstance.setSampler(name: String, value: RenderTarget, depth: Boolean) {
    setSampler(name, if (depth) LiveDepthTexture.of(value) else value)
}

val PostPass.effect: EffectInstance
    get() = (this as PostPassAccessor).`brokencore$getEffect`()
