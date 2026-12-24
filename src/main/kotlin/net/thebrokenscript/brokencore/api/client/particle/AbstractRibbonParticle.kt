package net.thebrokenscript.brokencore.api.client.particle

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Camera
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.TextureSheetParticle
import net.minecraft.world.phys.AABB
import net.thebrokenscript.brokencore.api.dsl.toFloat
import net.thebrokenscript.brokencore.api.dsl.toVector3d
import net.thebrokenscript.brokencore.api.util.Side
import net.thebrokenscript.brokencore.api.util.SideOnly
import net.thebrokenscript.brokencore.api.util.data.Chain
import net.thebrokenscript.brokencore.impl.mixinterfaces.ParticleRenderBoundsExt
import org.joml.Vector3d
import org.joml.Vector3f
import org.joml.Vector4f
import kotlin.math.max
import kotlin.math.min

@SideOnly(Side.CLIENT)
abstract class AbstractRibbonParticle protected constructor(
    level: ClientLevel, x: Double, y: Double, z: Double, quadCount: Int
): TextureSheetParticle(
    level, x, y, z
) {
    private var deltaMul = 0f
    private var deltaMulInclusive = 0f
    var currentLength: Int = 0; protected set(v) {
        if (v != field) {
            val extra = when(v) {
                0, 1 -> 0
                2 -> 1
                else -> 2
            }
            deltaMul = 1f / (v - extra)
            deltaMulInclusive = 1f / (v - extra + 1)
        }
        field = v
    }
    protected val chain = Chain<Vector3d>(quadCount)
    protected val lerpChain = Chain<Vector3d>(quadCount)
    abstract fun renderSegment(i: Int, relativePos: Vector3f, nextRelativePos: Vector3f, buffer: VertexConsumer, renderInfo: Camera, partialTicks: Float, light: Int)
    override fun render(buffer: VertexConsumer, renderInfo: Camera, partialTicks: Float) {
        if (currentLength < 1) return
        val light = getLightColor(partialTicks)
        repeat(chain.size) { index ->
            if (index + 1 < chain.size) {
                val pointA = chain[index]
                val pointB = lerpChain[index]
                pointA?.let { pointB?.let {
                    val nextA = chain[index + 1]
                    val nextB = lerpChain[index + 1]
                    nextA?.let { nextB?.let {
                        val f = Vector3d(pointA).lerp(pointB, partialTicks.toDouble())
                        val next = Vector3d(nextA).lerp(nextB, partialTicks.toDouble())
                        val p1 = Vector3d(f).sub(renderInfo.position.toVector3d()).toFloat()
                        val p2 = Vector3d(next).sub(renderInfo.position.toVector3d()).toFloat()
                        renderSegment(index, p2, p1, buffer, renderInfo, partialTicks, light)
                    } }
                } }
            }
        }
    }
    init {
        @Suppress("CAST_NEVER_SUCCEEDS")
        (this as ParticleRenderBoundsExt).`bc$setRenderBoundsModifier` { _ ->
            getRenderBounds()
        }
    }
    fun renderOriginal(buffer: VertexConsumer, renderInfo: Camera, partialTicks: Float) =
        super.render(buffer, renderInfo, partialTicks)

    open fun getRenderBounds(): AABB {
        val last = chain[max(0, currentLength - 1)] ?: Vector3d(x, y, z)
        return AABB(
            min(x, last.x),
            min(y, last.y),
            min(z, last.z),
            max(x, last.x),
            max(y, last.y),
            max(z, last.z),
        )
    }

    open fun makeSegmentPosition(forLerp: Boolean) = if (forLerp) Vector3d(x, y, z) else Vector3d(xo, yo, zo)
    open fun getSegmentUV(
        i: Int,
        relativePos: Vector3f,
        nextRelativePos: Vector3f,
        renderInfo: Camera, partialTicks: Float
    ) = Vector4f(
        sprite.getU(0f),
        sprite.getV(segmentDelta(i, true)),
        sprite.getU(1f),
        sprite.getV(segmentDelta(i + 1, true))
    )

    open fun segmentDelta(i: Int, endInclusive: Boolean = false) = if (currentLength == 0) 0f
    else i.toFloat() * (if (endInclusive) deltaMulInclusive else deltaMul)

    open fun getSegmentThickness(
        i: Int,
        relativePos: Vector3f,
        renderInfo: Camera, partialTicks: Float
    ) = segmentDelta(i)

    override fun tick() {
        chain.push(makeSegmentPosition(false))
        lerpChain.push(makeSegmentPosition(true))
        currentLength = min(currentLength + 1, chain.size)
        super.tick()
    }



    protected fun VertexConsumer.renderVertex(
        vec: Vector3f,
        u: Float,
        v: Float,
        light: Int,
    ) {
        addVertex(vec)
            .setUv(u, v)
            .setColor(this@AbstractRibbonParticle.rCol, this@AbstractRibbonParticle.gCol, this@AbstractRibbonParticle.bCol, this@AbstractRibbonParticle.alpha)
            .setLight(light)
    }
}