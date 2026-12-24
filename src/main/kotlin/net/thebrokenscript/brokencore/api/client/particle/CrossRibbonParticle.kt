package net.thebrokenscript.brokencore.api.client.particle

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.SpriteSet
import net.minecraft.core.Direction
import net.thebrokenscript.brokencore.api.dsl.orthoUnitVectors
import net.thebrokenscript.brokencore.api.global.toRadians
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import org.joml.Vector3f

@SideOnly(Side.CLIENT)
abstract class CrossRibbonParticle(level: ClientLevel, x: Double, y: Double, z: Double, segments: Int) : AbstractRibbonParticle(level, x, y, z,
    segments
) {
    override fun renderSegment(
        i: Int,
        relativePos: Vector3f,
        nextRelativePos: Vector3f,
        buffer: VertexConsumer,
        renderInfo: Camera,
        partialTicks: Float,
        light: Int
    ) {
        val dirVec = Vector3f(nextRelativePos).sub(relativePos).normalize()
        val w = .375f
        val uv = getSegmentUV(i, relativePos, nextRelativePos, renderInfo, partialTicks)
        val ortho = dirVec.orthoUnitVectors(Direction.Axis.Y)
        val xOfs = ortho.first.mul(w)
        val zOfs = ortho.second.mul(w)
        val xBL = Vector3f(relativePos).sub(xOfs)
        val xBR = Vector3f(relativePos).add(xOfs)
        val xTL = Vector3f(nextRelativePos).sub(xOfs)
        val xTR = Vector3f(nextRelativePos).add(xOfs)
        val zBL = Vector3f(relativePos).sub(zOfs)
        val zBR = Vector3f(relativePos).add(zOfs)
        val zTL = Vector3f(nextRelativePos).sub(zOfs)
        val zTR = Vector3f(nextRelativePos).add(zOfs)
        buffer.renderVertex(xBL, uv.x, uv.w, light)
        buffer.renderVertex(xTL, uv.x, uv.y, light)
        buffer.renderVertex(xTR, uv.z, uv.y, light)
        buffer.renderVertex(xBR, uv.z, uv.w, light)

        buffer.renderVertex(xBR, uv.x, uv.w, light)
        buffer.renderVertex(xTR, uv.x, uv.y, light)
        buffer.renderVertex(xTL, uv.z, uv.y, light)
        buffer.renderVertex(xBL, uv.z, uv.w, light)

        buffer.renderVertex(zBL, uv.x, uv.w, light)
        buffer.renderVertex(zTL, uv.x, uv.y, light)
        buffer.renderVertex(zTR, uv.z, uv.y, light)
        buffer.renderVertex(zBR, uv.z, uv.w, light)

        buffer.renderVertex(zBR, uv.x, uv.w, light)
        buffer.renderVertex(zTR, uv.x, uv.y, light)
        buffer.renderVertex(zTL, uv.z, uv.y, light)
        buffer.renderVertex(zBL, uv.z, uv.w, light)
    }
}